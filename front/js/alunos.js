/**
 * Alunos — listagem, cadastro via modal e link para detalhe.
 */
(function () {
    'use strict';

    let dataTable = null;

    function destroyTable() {
        if (dataTable) {
            dataTable.destroy();
            dataTable = null;
        }
    }

    function renderTable(alunos) {
        const tbody = document.querySelector('#dataTable tbody');
        tbody.innerHTML = '';

        alunos.forEach(function (aluno) {
            const tr = document.createElement('tr');
            tr.innerHTML =
                '<td>' + EscolaLayout.escapeHtml(aluno.nome || '') + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(aluno.email || '') + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(aluno.matricula || '') + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(aluno.cidade || '—') + '</td>' +
                '<td><a class="btn btn-info btn-sm" href="aluno-detalhe.html?id=' +
                encodeURIComponent(aluno.id) + '">Ver</a></td>';
            tbody.appendChild(tr);
        });

        destroyTable();
        dataTable = $('#dataTable').DataTable({
            language: EscolaLayout.DATA_TABLES_LANG,
            order: [[0, 'asc']],
            columnDefs: [
                { orderable: false, targets: 4 }
            ]
        });
    }

    async function loadAlunos() {
        try {
            const alunos = await api.getAlunos();
            renderTable(alunos);
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível carregar os alunos.');
        }
    }

    function validateForm(form) {
        const nome = form.nome;
        const email = form.email;
        const matricula = form.matricula;
        let valid = true;

        [nome, email, matricula].forEach(function (field) {
            field.classList.remove('is-invalid');
        });

        if (!nome.value.trim()) {
            nome.classList.add('is-invalid');
            valid = false;
        }

        if (!email.value.trim() || !email.checkValidity()) {
            email.classList.add('is-invalid');
            valid = false;
        }

        if (!matricula.value.trim()) {
            matricula.classList.add('is-invalid');
            valid = false;
        }

        return valid;
    }

    function enderecoIncompleto(aluno, cepInformado) {
        if (!cepInformado) {
            return false;
        }
        return !aluno.logradouro && !aluno.cidade;
    }

    async function handleSubmit(event) {
        event.preventDefault();
        const form = event.target;

        if (!validateForm(form)) {
            return;
        }

        const btn = document.getElementById('btnSalvarAluno');
        btn.disabled = true;

        const cepValue = form.cep.value.replace(/\D/g, '');
        const payload = {
            nome: form.nome.value.trim(),
            email: form.email.value.trim(),
            matricula: form.matricula.value.trim()
        };

        if (cepValue) {
            payload.cep = cepValue;
        }

        try {
            const aluno = await api.createAluno(payload);

            $('#modalAluno').modal('hide');
            EscolaLayout.showSuccess('Aluno cadastrado com sucesso.');

            if (enderecoIncompleto(aluno, cepValue)) {
                EscolaLayout.showWarning('CEP não encontrado. Aluno cadastrado sem endereço completo.');
            }

            await loadAlunos();
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível cadastrar o aluno.');
        } finally {
            btn.disabled = false;
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        EscolaLayout.initLayout('alunos');

        document.getElementById('formAluno').addEventListener('submit', handleSubmit);

        $('#modalAluno').on('hidden.bs.modal', function () {
            const form = document.getElementById('formAluno');
            form.reset();
            form.querySelectorAll('.is-invalid').forEach(function (el) {
                el.classList.remove('is-invalid');
            });
        });

        loadAlunos();
    });
})();
