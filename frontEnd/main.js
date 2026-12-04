// =====================================================================
// SGA - Front-end
// HTML + CSS + JavaScript puro, conversando com a API Javalin via fetch.
// Nenhuma regra de negócio é calculada aqui: média, situação, vagas e
// pré-requisitos são decididos pelo banco (procedures, triggers e views).
// =====================================================================


// ---------------------------------------------------------------------
// 1) Funções auxiliares
// ---------------------------------------------------------------------

// Endereço do servidor Javalin (back-end)
const SERVIDOR = "http://localhost:7070";

// Faz uma chamada à API. Se o servidor devolver {"erro": "..."}, lança um erro.
async function api(metodo, url, corpo) {
    url = SERVIDOR + url;
    const opcoes = { method: metodo, headers: { "Content-Type": "application/json" } };
    if (corpo !== undefined) {
        opcoes.body = JSON.stringify(corpo);
    }

    const resposta = await fetch(url, opcoes);

    if (resposta.status === 204) {
        return null; // DELETE não devolve corpo
    }

    const dados = await resposta.json();
    if (!resposta.ok) {
        throw new Error(dados.erro || "Erro " + resposta.status);
    }
    return dados;
}

// Mostra uma mensagem no topo da página (verde = sucesso, vermelho = erro)
function mostrarMensagem(texto, ehErro) {
    const div = document.getElementById("mensagem");
    div.textContent = texto;
    div.className = ehErro ? "erro" : "sucesso";
    setTimeout(() => { div.textContent = ""; div.className = ""; }, 5000);
}

// Devolve a classe CSS que dá cor a uma situação (só visual, não calcula nada)
function classeSituacao(valor) {
    if (typeof valor !== "string") return "";
    if (valor.startsWith("Aprovado")) return "sit-aprovado";
    if (valor.startsWith("Em exame")) return "sit-exame";
    if (valor.startsWith("Reprovado")) return "sit-reprovado";
    return "";
}

// Monta uma tabela HTML a partir de uma lista de objetos
// (usado em matrículas, histórico e relatórios)
function montarTabela(lista) {
    if (lista.length === 0) {
        return "<p>Nenhum registro encontrado.</p>";
    }
    const colunas = Object.keys(lista[0]);
    let html = "<table><tr>";
    for (const c of colunas) html += "<th>" + c + "</th>";
    html += "</tr>";
    for (const linha of lista) {
        html += "<tr>";
        for (const c of colunas) {
            const valor = linha[c] ?? "-";
            html += '<td class="' + classeSituacao(valor) + '">' + valor + "</td>";
        }
        html += "</tr>";
    }
    return html + "</table>";
}

// Preenche um <select> com os itens vindos da API
async function preencherSelect(idSelect, url, textoDoItem) {
    const select = document.getElementById(idSelect);
    const lista = await api("GET", url);
    select.innerHTML = '<option value="">-- selecione --</option>';
    for (const item of lista) {
        select.innerHTML += '<option value="' + item.id + '">' + textoDoItem(item) + "</option>";
    }
}

// Marca qual botão de um menu está ativo
function marcarBotao(seletor, botaoAtivo) {
    document.querySelectorAll(seletor).forEach(b => b.classList.remove("ativa"));
    botaoAtivo.classList.add("ativa");
}


// ---------------------------------------------------------------------
// 2) Configuração dos cadastros (CRUD)
//    Cada entidade diz: a URL da API e quais campos tem.
//    tipo: text | number | date | select (opções fixas) | ref (outra tabela)
// ---------------------------------------------------------------------

const cadastros = {
    cursos: {
        titulo: "Cursos",
        url: "/api/cursos",
        campos: [
            { nome: "nome", rotulo: "Nome", tipo: "text" },
            { nome: "cargaHorariaTotal", rotulo: "Carga horária", tipo: "number" },
            { nome: "turno", rotulo: "Turno", tipo: "select", opcoes: ["Matutino", "Vespertino", "Noturno"] }
        ]
    },
    professores: {
        titulo: "Professores",
        url: "/api/professores",
        campos: [
            { nome: "nome", rotulo: "Nome", tipo: "text" },
            { nome: "cpf", rotulo: "CPF (11 números)", tipo: "text" },
            { nome: "email", rotulo: "E-mail", tipo: "text" },
            { nome: "titulacao", rotulo: "Titulação", tipo: "select", opcoes: ["Especialista", "Mestre", "Doutor"] },
            { nome: "dataAdmissao", rotulo: "Data de admissão", tipo: "date" }
        ]
    },
    disciplinas: {
        titulo: "Disciplinas",
        url: "/api/disciplinas",
        campos: [
            { nome: "idCurso", rotulo: "Curso", tipo: "ref", url: "/api/cursos" },
            { nome: "nome", rotulo: "Nome", tipo: "text" },
            { nome: "cargaHoraria", rotulo: "Carga horária", tipo: "number" },
            { nome: "periodo", rotulo: "Período", tipo: "number" }
        ],
        mostrarPreRequisitos: true
    },
    turmas: {
        titulo: "Turmas",
        url: "/api/turmas",
        campos: [
            { nome: "idDisciplina", rotulo: "Disciplina", tipo: "ref", url: "/api/disciplinas" },
            { nome: "idProfessor", rotulo: "Professor", tipo: "ref", url: "/api/professores" },
            { nome: "semestre", rotulo: "Semestre (ex: 2026.2)", tipo: "text" },
            { nome: "vagas", rotulo: "Vagas", tipo: "number" },
            { nome: "totalAulas", rotulo: "Total de aulas", tipo: "number" }
        ]
    },
    alunos: {
        titulo: "Alunos",
        url: "/api/alunos",
        campos: [
            { nome: "ra", rotulo: "RA", tipo: "text" },
            { nome: "nome", rotulo: "Nome", tipo: "text" },
            { nome: "cpf", rotulo: "CPF (11 números)", tipo: "text" },
            { nome: "email", rotulo: "E-mail", tipo: "text" },
            { nome: "dataNascimento", rotulo: "Nascimento", tipo: "date" },
            { nome: "idCurso", rotulo: "Curso", tipo: "ref", url: "/api/cursos" }
        ],
        mostrarStatus: true
    }
};

// Guarda o id do registro que está sendo editado (null = cadastro novo)
const editando = {};

// Desenha o formulário + tabela de uma entidade dentro da área de cadastros
async function abrirCadastro(chave) {
    const cfg = cadastros[chave];
    const area = document.getElementById("areaCadastro");
    editando[chave] = null;
    marcarBotao("#submenu button", document.querySelector('#submenu button[data-cadastro="' + chave + '"]'));

    // --- Formulário ---
    let html = "<h2>" + cfg.titulo + "</h2>";
    html += '<form id="form-' + chave + '">';
    for (const campo of cfg.campos) {
        html += "<label>" + campo.rotulo + " ";
        if (campo.tipo === "select" || campo.tipo === "ref") {
            html += '<select name="' + campo.nome + '" required></select>';
        } else {
            html += '<input name="' + campo.nome + '" type="' + campo.tipo + '" required>';
        }
        html += "</label>";
    }
    html += '<button type="submit">Salvar</button> ';
    html += '<button type="button" id="cancelar-' + chave + '">Limpar</button>';
    html += "</form>";

    // Formulário extra para pré-requisitos (só em disciplinas)
    if (cfg.mostrarPreRequisitos) {
        html += '<form id="form-prereq">';
        html += 'Disciplina <select id="prereqDisc"></select> ';
        html += 'exige <select id="prereqReq"></select> ';
        html += '<button type="submit">Adicionar pré-requisito</button>';
        html += "</form>";
    }

    html += '<div id="tabela-' + chave + '"></div>';
    area.innerHTML = html;

    // --- Preenche os <select> ---
    const form = document.getElementById("form-" + chave);
    const nomesPorId = {}; // usado para mostrar nomes na tabela em vez de ids
    for (const campo of cfg.campos) {
        const select = form.elements[campo.nome];
        if (campo.tipo === "select") {
            for (const op of campo.opcoes) {
                select.innerHTML += "<option>" + op + "</option>";
            }
        }
        if (campo.tipo === "ref") {
            const lista = await api("GET", campo.url);
            nomesPorId[campo.nome] = {};
            select.innerHTML = '<option value="">-- selecione --</option>';
            for (const item of lista) {
                nomesPorId[campo.nome][item.id] = item.nome;
                select.innerHTML += '<option value="' + item.id + '">' + item.nome + "</option>";
            }
        }
    }

    // --- Eventos ---
    form.onsubmit = (e) => { e.preventDefault(); salvar(chave); };
    document.getElementById("cancelar-" + chave).onclick = () => {
        form.reset();
        editando[chave] = null;
    };

    await listar(chave, nomesPorId);
}

// Busca a lista na API e desenha a tabela
async function listar(chave, nomesPorId) {
    const cfg = cadastros[chave];
    const lista = await api("GET", cfg.url);

    let html = "<table><tr><th>Id</th>";
    for (const campo of cfg.campos) html += "<th>" + campo.rotulo + "</th>";
    if (cfg.mostrarPreRequisitos) html += "<th>Pré-requisitos</th>";
    if (cfg.mostrarStatus) html += "<th>Status</th>";
    html += "<th>Ações</th></tr>";

    for (const item of lista) {
        html += "<tr><td>" + item.id + "</td>";
        for (const campo of cfg.campos) {
            let valor = item[campo.nome];
            if (campo.tipo === "ref") valor = nomesPorId[campo.nome][valor] || valor;
            html += "<td>" + valor + "</td>";
        }

        if (cfg.mostrarPreRequisitos) {
            html += "<td>";
            for (const idReq of item.preRequisitos) {
                const nomeReq = (lista.find(d => d.id === idReq) || {}).nome || idReq;
                html += nomeReq + ' <button onclick="removerPreRequisito(' + item.id + "," + idReq + ')">x</button> ';
            }
            html += "</td>";
        }

        if (cfg.mostrarStatus) {
            html += "<td><select onchange=\"alterarStatus(" + item.id + ', this.value)">';
            for (const st of ["Ativo", "Trancado", "Formado"]) {
                html += "<option" + (st === item.status ? " selected" : "") + ">" + st + "</option>";
            }
            html += "</select></td>";
        }

        html += "<td>";
        html += "<button onclick=\"editar('" + chave + "'," + item.id + ')">Editar</button>';
        html += "<button onclick=\"excluir('" + chave + "'," + item.id + ')">Excluir</button>';
        html += "</td></tr>";
    }
    html += "</table>";
    document.getElementById("tabela-" + chave).innerHTML = html;

    // Atualiza os selects de pré-requisito com as disciplinas
    if (cfg.mostrarPreRequisitos) {
        let opcoes = "";
        for (const d of lista) opcoes += '<option value="' + d.id + '">' + d.nome + "</option>";
        document.getElementById("prereqDisc").innerHTML = opcoes;
        document.getElementById("prereqReq").innerHTML = opcoes;
        document.getElementById("form-prereq").onsubmit = adicionarPreRequisito;
    }
}

// Lê o formulário e envia POST (novo) ou PUT (edição)
async function salvar(chave) {
    const cfg = cadastros[chave];
    const form = document.getElementById("form-" + chave);

    const corpo = {};
    for (const campo of cfg.campos) {
        const valor = form.elements[campo.nome].value;
        // Campos numéricos e ids vão como número no JSON
        corpo[campo.nome] = (campo.tipo === "number" || campo.tipo === "ref") ? Number(valor) : valor;
    }

    try {
        if (editando[chave]) {
            await api("PUT", cfg.url + "/" + editando[chave], corpo);
            mostrarMensagem("Registro atualizado!");
        } else {
            await api("POST", cfg.url, corpo);
            mostrarMensagem("Registro cadastrado!");
        }
        await abrirCadastro(chave);
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
}

// Carrega um registro no formulário para edição
async function editar(chave, id) {
    const cfg = cadastros[chave];
    const form = document.getElementById("form-" + chave);
    try {
        const item = await api("GET", cfg.url + "/" + id);
        for (const campo of cfg.campos) {
            form.elements[campo.nome].value = item[campo.nome];
        }
        editando[chave] = id;
        form.scrollIntoView();
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
}

async function excluir(chave, id) {
    if (!confirm("Deseja excluir o registro " + id + "?")) return;
    try {
        await api("DELETE", cadastros[chave].url + "/" + id);
        mostrarMensagem("Registro excluído!");
        await abrirCadastro(chave);
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
}

// Pré-requisitos (a procedure/serviço recusa repetido, ela mesma e circular)
async function adicionarPreRequisito(e) {
    e.preventDefault();
    const id = document.getElementById("prereqDisc").value;
    const idRequisito = Number(document.getElementById("prereqReq").value);
    try {
        await api("POST", "/api/disciplinas/" + id + "/pre-requisitos", { idRequisito: idRequisito });
        mostrarMensagem("Pré-requisito adicionado!");
        await abrirCadastro("disciplinas");
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
}

async function removerPreRequisito(id, idRequisito) {
    try {
        await api("DELETE", "/api/disciplinas/" + id + "/pre-requisitos/" + idRequisito);
        mostrarMensagem("Pré-requisito removido!");
        await abrirCadastro("disciplinas");
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
}

// Status do aluno: Ativo, Trancado ou Formado
async function alterarStatus(id, status) {
    try {
        await api("PUT", "/api/alunos/" + id + "/status", { status: status });
        mostrarMensagem("Status alterado para " + status + "!");
    } catch (erro) {
        mostrarMensagem(erro.message, true);
        await abrirCadastro("alunos");
    }
}

document.querySelectorAll("#submenu button").forEach(botao => {
    botao.onclick = () => abrirCadastro(botao.dataset.cadastro);
});


// ---------------------------------------------------------------------
// 3) Matricular aluno (sp_matricular_aluno)
// ---------------------------------------------------------------------

async function abrirMatricular() {
    await preencherSelect("matAluno", "/api/alunos", a => a.ra + " - " + a.nome + " (" + a.status + ")");
    await preencherSelect("matTurma", "/api/turmas", t => "Turma " + t.id + " - semestre " + t.semestre);
}

document.getElementById("formMatricula").onsubmit = async (e) => {
    e.preventDefault();
    const corpo = {
        idAluno: Number(document.getElementById("matAluno").value),
        idTurma: Number(document.getElementById("matTurma").value)
    };
    try {
        const m = await api("POST", "/api/matriculas", corpo);
        mostrarMensagem("Matrícula realizada! Id da matrícula: " + m.id);
        document.getElementById("resultadoMatricula").innerHTML = montarTabela([m]);
    } catch (erro) {
        // Turma lotada, sem pré-requisito, aluno trancado... a mensagem vem do banco
        mostrarMensagem(erro.message, true);
    }
};


// ---------------------------------------------------------------------
// 4) Lançar notas / exame (sp_lancar_notas e sp_lancar_exame)
// ---------------------------------------------------------------------

function mostrarMatricula(m) {
    document.getElementById("resultadoNotas").innerHTML = montarTabela([m]);
    // Já deixa o id preenchido nos formulários de notas e exame
    document.getElementById("notasId").value = m.id;
    document.getElementById("exameId").value = m.id;
}

document.getElementById("formConsulta").onsubmit = async (e) => {
    e.preventDefault();
    const id = document.getElementById("consultaId").value;
    try {
        mostrarMatricula(await api("GET", "/api/matriculas/" + id));
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
};

document.getElementById("formNotas").onsubmit = async (e) => {
    e.preventDefault();
    const id = document.getElementById("notasId").value;
    const corpo = {
        n1: Number(document.getElementById("n1").value),
        n2: Number(document.getElementById("n2").value),
        faltas: Number(document.getElementById("faltas").value)
    };
    try {
        const m = await api("PUT", "/api/matriculas/" + id + "/notas", corpo);
        mostrarMensagem("Notas lançadas! Situação: " + m.situacao);
        mostrarMatricula(m);
    } catch (erro) {
        // Ex.: nota 11 -> o CHECK do banco recusa (RN07)
        mostrarMensagem(erro.message, true);
    }
};

document.getElementById("formExame").onsubmit = async (e) => {
    e.preventDefault();
    const id = document.getElementById("exameId").value;
    const corpo = { exame: Number(document.getElementById("notaExame").value) };
    try {
        const m = await api("PUT", "/api/matriculas/" + id + "/exame", corpo);
        mostrarMensagem("Exame lançado! Situação: " + m.situacao);
        mostrarMatricula(m);
    } catch (erro) {
        // Ex.: aluno que não está "Em exame" -> a procedure recusa
        mostrarMensagem(erro.message, true);
    }
};


// ---------------------------------------------------------------------
// 5) Relatórios (views do banco + histórico)
// ---------------------------------------------------------------------

async function mostrarRelatorio(url) {
    try {
        const lista = await api("GET", url);
        document.getElementById("resultadoRelatorio").innerHTML = montarTabela(lista);
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
}

// Pega o aluno escolhido; avisa se nenhum foi selecionado
function alunoSelecionado() {
    const id = document.getElementById("relAluno").value;
    if (!id) mostrarMensagem("Selecione um aluno.", true);
    return id;
}

document.getElementById("btnLotacao").onclick = () => mostrarRelatorio("/api/relatorios/lotacao");
document.getElementById("btnDesempenho").onclick = () => mostrarRelatorio("/api/relatorios/desempenho");
document.getElementById("btnBoletim").onclick = () => {
    const id = alunoSelecionado();
    if (id) mostrarRelatorio("/api/relatorios/boletim/" + id);
};
document.getElementById("btnHistorico").onclick = () => {
    const id = alunoSelecionado();
    if (id) mostrarRelatorio("/api/alunos/" + id + "/historico");
};


// ---------------------------------------------------------------------
// 6) Menu principal
// ---------------------------------------------------------------------

async function trocarAba(nome) {
    document.querySelectorAll(".aba").forEach(s => s.classList.remove("ativa"));
    document.getElementById(nome).classList.add("ativa");
    marcarBotao("#menu button", document.querySelector('#menu button[data-aba="' + nome + '"]'));

    try {
        if (nome === "cadastros") {
            await abrirCadastro("cursos");
        } else if (nome === "matricular") {
            await abrirMatricular();
        } else if (nome === "relatorios") {
            await preencherSelect("relAluno", "/api/alunos", a => a.ra + " - " + a.nome);
        }
    } catch (erro) {
        mostrarMensagem("Não foi possível falar com o servidor: " + erro.message, true);
    }
}

document.querySelectorAll("#menu button").forEach(botao => {
    botao.onclick = () => trocarAba(botao.dataset.aba);
});

trocarAba("cadastros"); // tela inicial