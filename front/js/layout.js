/**
 * Layout compartilhado Escola — menu ativo e alertas Bootstrap.
 */
(function (global) {
    'use strict';

    const NAV_ITEMS = [
        { id: 'dashboard', label: 'Dashboard', href: 'index.html', icon: 'fa-tachometer-alt' },
        { id: 'professores', label: 'Professores', href: 'professores.html', icon: 'fa-chalkboard-teacher' },
        { id: 'alunos', label: 'Alunos', href: 'alunos.html', icon: 'fa-user-graduate' },
        { id: 'materias', label: 'Matérias', href: 'materias.html', icon: 'fa-book' },
        { id: 'notas', label: 'Notas', href: 'notas.html', icon: 'fa-clipboard-list' }
    ];

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    function renderSidebar(activePage) {
        const sidebar = document.getElementById('accordionSidebar');
        if (!sidebar) {
            return;
        }

        const itemsHtml = NAV_ITEMS.map(function (item) {
            const activeClass = item.id === activePage ? ' active' : '';
            return (
                '<li class="nav-item' + activeClass + '">' +
                '<a class="nav-link" href="' + item.href + '">' +
                '<i class="fas fa-fw ' + item.icon + '"></i>' +
                '<span>' + item.label + '</span>' +
                '</a></li>'
            );
        }).join('');

        sidebar.innerHTML =
            '<a class="sidebar-brand d-flex align-items-center justify-content-center" href="index.html">' +
            '<div class="sidebar-brand-icon rotate-n-15">' +
            '<i class="fas fa-school"></i>' +
            '</div>' +
            '<div class="sidebar-brand-text mx-3">Escola</div>' +
            '</a>' +
            '<hr class="sidebar-divider my-0">' +
            itemsHtml +
            '<hr class="sidebar-divider d-none d-md-block">' +
            '<div class="text-center d-none d-md-inline">' +
            '<button class="rounded-circle border-0" id="sidebarToggle"></button>' +
            '</div>';
    }

    function setActivePage(pageId) {
        renderSidebar(pageId);
    }

    function getAlertContainer() {
        let container = document.getElementById('escola-alert-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'escola-alert-container';
            container.className = 'container-fluid px-4 pt-3';
            const content = document.getElementById('content');
            if (content && content.firstChild) {
                content.insertBefore(container, content.firstChild);
            } else if (content) {
                content.appendChild(container);
            } else {
                document.body.prepend(container);
            }
        }
        return container;
    }

    function showAlert(type, message, autoDismissMs) {
        const container = getAlertContainer();
        const alert = document.createElement('div');
        alert.className = 'alert alert-' + type + ' alert-dismissible fade show';
        alert.setAttribute('role', 'alert');
        alert.innerHTML =
            escapeHtml(message) +
            '<button type="button" class="close" data-dismiss="alert" aria-label="Fechar">' +
            '<span aria-hidden="true">&times;</span></button>';
        container.appendChild(alert);

        if (autoDismissMs !== false) {
            const delay = autoDismissMs || 5000;
            setTimeout(function () {
                if (typeof $ !== 'undefined') {
                    $(alert).alert('close');
                } else {
                    alert.remove();
                }
            }, delay);
        }
    }

    function showSuccess(message) {
        showAlert('success', message);
    }

    function showError(message) {
        showAlert('danger', message, false);
    }

    function showWarning(message) {
        showAlert('warning', message);
    }

    function inferPageFromPath() {
        const file = (window.location.pathname.split('/').pop() || 'index.html').toLowerCase();
        if (file === 'index.html') {
            return 'dashboard';
        }
        if (file === 'professores.html') {
            return 'professores';
        }
        if (file === 'alunos.html' || file === 'aluno-detalhe.html') {
            return 'alunos';
        }
        if (file === 'materias.html') {
            return 'materias';
        }
        if (file === 'notas.html') {
            return 'notas';
        }
        return 'dashboard';
    }

    function initLayout(activePage) {
        const page = activePage || inferPageFromPath();
        renderSidebar(page);
    }

    const DATA_TABLES_LANG = {
        emptyTable: 'Nenhum registro encontrado.',
        info: 'Mostrando _START_ a _END_ de _TOTAL_ registros',
        infoEmpty: 'Nenhum registro encontrado.',
        infoFiltered: '(filtrado de _MAX_ registros)',
        lengthMenu: 'Mostrar _MENU_ registros',
        search: 'Buscar:',
        zeroRecords: 'Nenhum registro encontrado.',
        paginate: {
            first: 'Primeiro',
            last: 'Último',
            next: 'Próximo',
            previous: 'Anterior'
        }
    };

    global.EscolaLayout = {
        NAV_ITEMS: NAV_ITEMS,
        DATA_TABLES_LANG: DATA_TABLES_LANG,
        escapeHtml: escapeHtml,
        setActivePage: setActivePage,
        initLayout: initLayout,
        showAlert: showAlert,
        showSuccess: showSuccess,
        showError: showError,
        showWarning: showWarning
    };
})(typeof window !== 'undefined' ? window : globalThis);
