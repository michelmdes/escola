/**
 * Professores — listagem DataTables e cadastro via modal.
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

    function renderTable(professores) {
        const tbody = document.querySelector('#dataTable tbody');
        tbody.innerHTML = '';

        professores.forEach(function (professor) {
            const tr = document.createElement('tr');
            tr.innerHTML =
                '<td>' + EscolaLayout.escapeHtml(professor.nome || '') + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(professor.email || '') + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(professor.especialidade || '—') + '</td>';
            tbody.appendChild(tr);
        });

        destroyTable();
        dataTable = $('#dataTable').DataTable({
            language: EscolaLayout.DATA_TABLES_LANG,
            order: [[0, 'asc']]
        });
    }

    async function loadProfessores() {
        try {
            const professores = await api.getProfessores();
            renderTable(professores);
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível carregar os professores.');
        }
    }

    function validateForm(form) {
        const nome = form.nome;
        const email = form.email;
        let valid = true;

        nome.classList.remove('is-invalid');
        email.classList.remove('is-invalid');

        if (!nome.value.trim()) {
            nome.classList.add('is-invalid');
            valid = false;
        }

        if (!email.value.trim() || !email.checkValidity()) {
            email.classList.add('is-invalid');
            valid = false;
        }

        return valid;
    }

    async function handleSubmit(event) {
        event.preventDefault();
        const form = event.target;

        if (!validateForm(form)) {
            return;
        }

        const btn = document.getElementById('btnSalvarProfessor');
        btn.disabled = true;

        try {
            await api.createProfessor({
                nome: form.nome.value.trim(),
                email: form.email.value.trim(),
                especialidade: form.especialidade.value.trim() || null
            });

            $('#modalProfessor').modal('hide');
            EscolaLayout.showSuccess('Professor cadastrado com sucesso.');
            await loadProfessores();
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível cadastrar o professor.');
        } finally {
            btn.disabled = false;
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        EscolaLayout.initLayout('professores');

        document.getElementById('formProfessor').addEventListener('submit', handleSubmit);

        $('#modalProfessor').on('hidden.bs.modal', function () {
            const form = document.getElementById('formProfessor');
            form.reset();
            form.querySelectorAll('.is-invalid').forEach(function (el) {
                el.classList.remove('is-invalid');
            });
        });

        loadProfessores();
    });
})();
