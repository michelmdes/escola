/**
 * Matérias — listagem com join de professor e cadastro via modal.
 */
(function () {
    'use strict';

    let dataTable = null;
    let professores = [];
    let professorMap = {};

    function destroyTable() {
        if (dataTable) {
            dataTable.destroy();
            dataTable = null;
        }
    }

    function buildProfessorMap(list) {
        professorMap = {};
        list.forEach(function (professor) {
            professorMap[professor.id] = professor.nome;
        });
    }

    function professorNome(professorId) {
        return professorMap[professorId] || '—';
    }

    function renderTable(materias) {
        const tbody = document.querySelector('#dataTable tbody');
        tbody.innerHTML = '';

        materias.forEach(function (materia) {
            const tr = document.createElement('tr');
            tr.innerHTML =
                '<td>' + EscolaLayout.escapeHtml(materia.nome || '') + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(String(materia.cargaHoraria)) + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(professorNome(materia.professorId)) + '</td>';
            tbody.appendChild(tr);
        });

        destroyTable();
        dataTable = $('#dataTable').DataTable({
            language: EscolaLayout.DATA_TABLES_LANG,
            order: [[0, 'asc']]
        });
    }

    function populateProfessorSelect() {
        const select = document.getElementById('materiaProfessorId');
        select.innerHTML = '<option value="">Selecione...</option>';
        professores.forEach(function (professor) {
            const option = document.createElement('option');
            option.value = professor.id;
            option.textContent = professor.nome;
            select.appendChild(option);
        });
    }

    function updateNovoButtonState() {
        const btn = document.getElementById('btnNovoMateria');
        btn.disabled = professores.length === 0;
    }

    function openModal() {
        const semProfessores = document.getElementById('modalMateriaSemProfessores');
        const fields = document.getElementById('modalMateriaFields');
        const btnSalvar = document.getElementById('btnSalvarMateria');

        if (professores.length === 0) {
            semProfessores.classList.remove('d-none');
            fields.classList.add('d-none');
            btnSalvar.disabled = true;
        } else {
            semProfessores.classList.add('d-none');
            fields.classList.remove('d-none');
            btnSalvar.disabled = false;
            populateProfessorSelect();
        }

        $('#modalMateria').modal('show');
    }

    async function loadData() {
        try {
            professores = await api.getProfessores();
            buildProfessorMap(professores);
            updateNovoButtonState();

            const materias = await api.getMaterias();
            renderTable(materias);
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível carregar as matérias.');
        }
    }

    function validateForm(form) {
        const nome = form.nome;
        const cargaHoraria = form.cargaHoraria;
        const professorId = form.professorId;
        let valid = true;

        nome.classList.remove('is-invalid');
        cargaHoraria.classList.remove('is-invalid');
        professorId.classList.remove('is-invalid');

        if (!nome.value.trim()) {
            nome.classList.add('is-invalid');
            valid = false;
        }

        const carga = parseInt(cargaHoraria.value, 10);
        if (!cargaHoraria.value || isNaN(carga) || carga <= 0) {
            cargaHoraria.classList.add('is-invalid');
            valid = false;
        }

        if (!professorId.value) {
            professorId.classList.add('is-invalid');
            valid = false;
        }

        return valid;
    }

    async function handleSubmit(event) {
        event.preventDefault();
        const form = event.target;

        if (professores.length === 0) {
            return;
        }

        if (!validateForm(form)) {
            return;
        }

        const btn = document.getElementById('btnSalvarMateria');
        btn.disabled = true;

        try {
            await api.createMateria({
                nome: form.nome.value.trim(),
                cargaHoraria: parseInt(form.cargaHoraria.value, 10),
                professorId: parseInt(form.professorId.value, 10)
            });

            $('#modalMateria').modal('hide');
            EscolaLayout.showSuccess('Matéria cadastrada com sucesso.');
            await loadData();
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível cadastrar a matéria.');
        } finally {
            btn.disabled = professores.length === 0;
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        EscolaLayout.initLayout('materias');

        document.getElementById('btnNovoMateria').addEventListener('click', openModal);
        document.getElementById('formMateria').addEventListener('submit', handleSubmit);

        $('#modalMateria').on('hidden.bs.modal', function () {
            const form = document.getElementById('formMateria');
            form.reset();
            form.querySelectorAll('.is-invalid').forEach(function (el) {
                el.classList.remove('is-invalid');
            });
        });

        loadData();
    });
})();
