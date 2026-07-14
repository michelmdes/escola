/**
 * Dashboard Escola — contadores e gráfico de faixas de média.
 */
(function () {
    'use strict';

    const FAIXAS = [
        { label: '0 – 2', min: 0, max: 2 },
        { label: '2 – 4', min: 2, max: 4 },
        { label: '4 – 6', min: 4, max: 6 },
        { label: '6 – 8', min: 6, max: 8 },
        { label: '8 – 10', min: 8, max: 10.0001 }
    ];

    let chartInstance = null;

    function setText(id, value) {
        const el = document.getElementById(id);
        if (el) {
            el.textContent = String(value);
        }
    }

    function bucketIndex(media) {
        for (let i = 0; i < FAIXAS.length; i++) {
            const faixa = FAIXAS[i];
            if (media >= faixa.min && media < faixa.max) {
                return i;
            }
        }
        return FAIXAS.length - 1;
    }

    function showChartPlaceholder() {
        const canvas = document.getElementById('chartMedias');
        const placeholder = document.getElementById('chartMediasPlaceholder');
        if (canvas) {
            canvas.classList.add('d-none');
        }
        if (placeholder) {
            placeholder.classList.remove('d-none');
        }
        if (chartInstance) {
            chartInstance.destroy();
            chartInstance = null;
        }
    }

    function renderChart(counts) {
        const canvas = document.getElementById('chartMedias');
        const placeholder = document.getElementById('chartMediasPlaceholder');
        if (!canvas || typeof Chart === 'undefined') {
            return;
        }

        canvas.classList.remove('d-none');
        if (placeholder) {
            placeholder.classList.add('d-none');
        }

        if (chartInstance) {
            chartInstance.destroy();
        }

        Chart.defaults.global.defaultFontFamily = 'Nunito, -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif';
        Chart.defaults.global.defaultFontColor = '#858796';

        chartInstance = new Chart(canvas.getContext('2d'), {
            type: 'bar',
            data: {
                labels: FAIXAS.map(function (f) { return f.label; }),
                datasets: [{
                    label: 'Alunos',
                    backgroundColor: '#4e73df',
                    hoverBackgroundColor: '#2e59d9',
                    borderColor: '#4e73df',
                    data: counts
                }]
            },
            options: {
                maintainAspectRatio: false,
                legend: { display: false },
                scales: {
                    xAxes: [{
                        gridLines: { display: false, drawBorder: false }
                    }],
                    yAxes: [{
                        ticks: {
                            min: 0,
                            precision: 0,
                            stepSize: 1
                        },
                        gridLines: {
                            color: 'rgb(234, 236, 244)',
                            zeroLineColor: 'rgb(234, 236, 244)',
                            drawBorder: false,
                            borderDash: [2],
                            zeroLineBorderDash: [2]
                        }
                    }]
                }
            }
        });
    }

    async function loadMediasChart(alunos) {
        const counts = FAIXAS.map(function () { return 0; });
        let mediasColetadas = 0;

        for (let i = 0; i < alunos.length; i++) {
            const aluno = alunos[i];
            const notas = await api.getNotasAluno(aluno.id);
            if (!notas || notas.length === 0) {
                continue;
            }
            const mediaResp = await api.getMediaAluno(aluno.id);
            if (!mediaResp || mediaResp.media === undefined) {
                continue;
            }
            mediasColetadas++;
            counts[bucketIndex(mediaResp.media)]++;
        }

        if (mediasColetadas === 0) {
            showChartPlaceholder();
        } else {
            renderChart(counts);
        }
    }

    async function loadDashboard() {
        EscolaLayout.initLayout('dashboard');

        try {
            const [professores, alunos, materias, notas] = await Promise.all([
                api.getProfessores(),
                api.getAlunos(),
                api.getMaterias(),
                api.getNotas()
            ]);

            setText('totalProfessores', professores.length);
            setText('totalAlunos', alunos.length);
            setText('totalMaterias', materias.length);
            setText('totalNotas', notas.length);

            await loadMediasChart(alunos);
        } catch (err) {
            EscolaLayout.showError(err.message || 'Não foi possível carregar o dashboard.');
            showChartPlaceholder();
        }
    }

    document.addEventListener('DOMContentLoaded', loadDashboard);
})();
