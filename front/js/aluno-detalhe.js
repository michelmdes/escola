/**
 * Detalhe do aluno — dados, notas e média.
 */
(function () {
    'use strict';

    function getAlunoIdFromQuery() {
        const params = new URLSearchParams(window.location.search);
        const id = params.get('id');
        if (!id) {
            return null;
        }
        const parsed = parseInt(id, 10);
        return isNaN(parsed) ? null : parsed;
    }

    function formatEndereco(aluno) {
        const partes = [];
        if (aluno.logradouro) {
            partes.push(aluno.logradouro);
        }
        if (aluno.cidade) {
            partes.push(aluno.cidade);
        }
        if (aluno.uf) {
            partes.push(aluno.uf);
        }
        return partes.length > 0 ? partes.join(', ') : '—';
    }

    function setText(id, value) {
        const el = document.getElementById(id);
        if (el) {
            el.textContent = value;
        }
    }

    function renderNotas(notas, materiaMap) {
        const empty = document.getElementById('notasEmpty');
        const wrap = document.getElementById('notasTableWrap');
        const tbody = document.querySelector('#notasTable tbody');

        tbody.innerHTML = '';

        if (!notas || notas.length === 0) {
            empty.classList.remove('d-none');
            wrap.classList.add('d-none');
            return;
        }

        empty.classList.add('d-none');
        wrap.classList.remove('d-none');

        notas.forEach(function (nota) {
            const tr = document.createElement('tr');
            const materiaNome = materiaMap[nota.materiaId] || 'Matéria #' + nota.materiaId;
            tr.innerHTML =
                '<td>' + EscolaLayout.escapeHtml(materiaNome) + '</td>' +
                '<td>' + EscolaLayout.escapeHtml(String(nota.valor)) + '</td>';
            tbody.appendChild(tr);
        });
    }

    async function loadDetalhe(alunoId) {
        const loading = document.getElementById('alunoDetalheLoading');
        const conteudo = document.getElementById('alunoDetalheConteudo');

        try {
            const [aluno, notas, materias] = await Promise.all([
                api.getAluno(alunoId),
                api.getNotasAluno(alunoId),
                api.getMaterias()
            ]);

            const materiaMap = {};
            materias.forEach(function (materia) {
                materiaMap[materia.id] = materia.nome;
            });

            setText('alunoNome', aluno.nome || '—');
            setText('alunoEmail', aluno.email || '—');
            setText('alunoMatricula', aluno.matricula || '—');
            setText('alunoCep', aluno.cep || '—');
            setText('alunoEndereco', formatEndereco(aluno));

            if (!notas || notas.length === 0) {
                setText('alunoMedia', 'Indisponível');
            } else {
                const mediaResp = await api.getMediaAluno(alunoId);
                setText('alunoMedia', mediaResp && mediaResp.media !== undefined
                    ? mediaResp.media.toFixed(2)
                    : 'Indisponível');
            }

            renderNotas(notas, materiaMap);

            loading.classList.add('d-none');
            conteudo.classList.remove('d-none');
        } catch (err) {
            loading.classList.add('d-none');
            EscolaLayout.showError(err.message || 'Não foi possível carregar os dados do aluno.');
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        EscolaLayout.initLayout('alunos');

        const alunoId = getAlunoIdFromQuery();
        if (alunoId === null) {
            document.getElementById('alunoDetalheLoading').classList.add('d-none');
            EscolaLayout.showError('Aluno não informado. Volte à listagem e selecione um aluno.');
            return;
        }

        loadDetalhe(alunoId);
    });
})();
