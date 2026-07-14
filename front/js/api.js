/**
 * Cliente REST Escola — mesma origem (Spring Boot + front/).
 */
(function (global) {
    'use strict';

    const BASE_URL = '';

    async function request(method, path, body) {
        const options = {
            method: method,
            headers: {}
        };

        if (body !== undefined) {
            options.headers['Content-Type'] = 'application/json';
            options.body = JSON.stringify(body);
        }

        let response;
        try {
            response = await fetch(BASE_URL + path, options);
        } catch (err) {
            throw new Error('Não foi possível conectar ao servidor. Tente novamente.');
        }

        if (response.ok) {
            if (response.status === 204) {
                return null;
            }
            const contentType = response.headers.get('Content-Type') || '';
            if (contentType.includes('application/json')) {
                return response.json();
            }
            return null;
        }

        let message = defaultMessage(response.status);
        try {
            const payload = await response.json();
            if (payload && payload.erro) {
                message = payload.erro;
            }
        } catch (ignore) {
            // resposta não-JSON (ex.: 404 Spring default)
        }

        const error = new Error(message);
        error.status = response.status;
        throw error;
    }

    function defaultMessage(status) {
        if (status === 404) {
            return 'Registro não encontrado.';
        }
        if (status >= 500) {
            return 'Erro interno. Tente novamente.';
        }
        return 'Não foi possível concluir a operação.';
    }

    function get(path) {
        return request('GET', path);
    }

    function post(path, body) {
        return request('POST', path, body);
    }

    const api = {
        getHealth: function () {
            return get('/health');
        },
        getProfessores: function () {
            return get('/professores');
        },
        getProfessor: function (id) {
            return get('/professores/' + encodeURIComponent(id));
        },
        createProfessor: function (body) {
            return post('/professores', body);
        },
        getMaterias: function () {
            return get('/materias');
        },
        createMateria: function (body) {
            return post('/materias', body);
        },
        getAlunos: function () {
            return get('/alunos');
        },
        getAluno: function (id) {
            return get('/alunos/' + encodeURIComponent(id));
        },
        createAluno: function (body) {
            return post('/alunos', body);
        },
        getNotasAluno: function (alunoId) {
            return get('/alunos/' + encodeURIComponent(alunoId) + '/notas');
        },
        getMediaAluno: function (alunoId) {
            return request('GET', '/alunos/' + encodeURIComponent(alunoId) + '/media')
                .catch(function (err) {
                    if (err.status === 400) {
                        return null;
                    }
                    throw err;
                });
        },
        getNotas: function () {
            return get('/notas');
        },
        createNota: function (body) {
            return post('/notas', body);
        }
    };

    global.api = api;
})(typeof window !== 'undefined' ? window : globalThis);
