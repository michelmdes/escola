/**
 * Notas — listagem com join de aluno/matrícula e cadastro via modal.
 */
(function () {
    'use strict';

    let dataTable = null;
    let alunos = [];
    let materias = [];
    let alunoMap = {};
    let materiaMap = {};

    function destroyTable() {
        if (dataTable) {
            dataTable.destroy();
            dataTable = null;
        }
    }

    function buildMaps() {
        alunoMap = {};
        materiaMap = {};

        alunos.forEach(function (aluno) {
            alunoMap[aluno.id] = aluno.nome + ' (' + aluno.matricula + ')';
        });

        materias.forEach(function (materia) {
            materiaMap[materia.id] = materia.nome;
        });
    }

    function canCreateNota() {
        return alunos.length > 0 && materias.length > 0;
    }

    function renderTable(notas) {
        const tbody = document.querySelector('#dataTable tbody');
        tbody.innerHTML = '';

        notas.forEach(function (nota) {
            const tr = document.createElement('tr');
            tr.innerHTML =
                '<td>' + EscolaLayout.escapeHtml(alunoMap[nota.alunoId] || 'Aluno #' + nota.alunoId) + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(materiaMap[nota.materiaId] || 'Matéria #' + nota.materiaId) + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(String(nota.valor)) + '</td>';
            tbody.appendChild(tr);
        });

        destroyTable();
        dataTable = $('#dataTable').DataTable({
            language: EscolaLayout.DATA_TABLES_LANG,
            order: [[0, 'asc']]
        });
    }

    function populateSelects() {
        const alunoSelect = document.getElementById('notaAlunoId');
        const materiaSelect = document.getElementById('notaMateriaId');

        alunoSelect.innerHTML = '<option value="">Selecione...</option>';
        materiaSelect.innerHTML = '<option value="">Selecione...</option>';

        alunos.forEach(function (aluno) {
            const option = document.createElement('option');
            option.value = aluno.id;
            option.textContent = aluno.nome + ' (' + aluno.matricula + ')';
            alunoSelect.appendChild(option);
        });

        materias.forEach(function (materia) {
            const option = document.createElement('option');
            option.value = materia.id;
            option.textContent = materia.nome;
            materiaSelect.appendChild(option);
        });
    }

    function updateNovoButtonState() {
        document.getElementById('btnNovoNota').disabled = !canCreateNota();
    }

    function openModal() {
        const semDados = document.getElementById('modalNotaSemDados');
        const fields = document.getElementById('modalNotaFields');
        const btnSalvar = document.getElementById('btnSalvarNota');

        if (!canCreateNota()) {
            semDados.classList.remove('d-none');
            fields.classList.add('d-none');
            btnSalvar.disabled = true;
        } else {
            semDados.classList.add('d-none');
            fields.classList.remove('d-none');
            btnSalvar.disabled = false;
            populateSelects();
        }

        $('#modalNota').modal('show');
    }

    async function loadData() {
        try {
            [alunos, materias] = await Promise.all([
                api.getAlunos(),
                api.getMaterias()
            ]);

            buildMaps();
            updateNovoButtonState();

            const notas = await api.getNotas();
            renderTable(notas);
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível carregar as notas.');
        }
    }

    function validateForm(form) {
        const alunoId = form.alunoId;
        const materiaId = form.materiaId;
        const valor = form.valor;
        let valid = true;

        [alunoId, materiaId, valor].forEach(function (field) {
            field.classList.remove('is-invalid');
        });

        if (!alunoId.value) {
            alunoId.classList.add('is-invalid');
            valid = false;
        }

        if (!materiaId.value) {
            materiaId.classList.add('is-invalid');
            valid = false;
        }

        const nota = parseFloat(valor.value);
        if (valor.value === '' || isNaN(nota) || nota < 0 || nota > 10) {
            valor.classList.add('is-invalid');
            valid = false;
        }

        return valid;
    }

    async function handleSubmit(event) {
        event.preventDefault();
        const form = event.target;

        if (!canCreateNota()) {
            return;
        }

        if (!validateForm(form)) {
            return;
        }

        const btn = document.getElementById('btnSalvarNota');
        btn.disabled = true;

        try {
            await api.createNota({
                alunoId: parseInt(form.alunoId.value, 10),
                materiaId: parseInt(form.materiaId.value, 10),
                valor: parseFloat(form.valor.value)
            });

            $('#modalNota').modal('hide');
            EscolaLayout.showSuccess('Nota registrada com sucesso.');
            await loadData();
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível registrar a nota.');
        } finally {
            btn.disabled = !canCreateNota();
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        EscolaLayout.initLayout('notas');

        document.getElementById('btnNovoNota').addEventListener('click', openModal);
        document.getElementById('formNota').addEventListener('submit', handleSubmit);

        $('#modalNota').on('hidden.bs.modal', function () {
            const form = document.getElementById('formNota');
            form.reset();
            form.querySelectorAll('.is-invalid').forEach(function (el) {
                el.classList.remove('is-invalid');
            });
        });

        loadData();
    });
})();
