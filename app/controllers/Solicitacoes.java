

package controllers;

import java.util.List;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Date;
import java.util.Map;
import java.util.LinkedHashMap;
import java.text.SimpleDateFormat;
import java.text.ParseException;

import models.Solicitacao;
import models.HistoricoSolicitacao;
import models.Status;
import models.TipoServico;
import models.Prioridade;
import models.Pessoa;

import play.mvc.Controller;
import play.mvc.With;

import security.Administrador;
import security.Seguranca;

@With(Seguranca.class)
public class Solicitacoes extends Controller {

    // FORMULÁRIO DE NOVA SOLICITAÇÃO

    public static void form() {

        if (!Seguranca.temPerfil("SOLICITANTE")) {
            listarSemFiltros();
            return;
        }

        Solicitacao solicitacao = new Solicitacao();

        List<TipoServico> tiposServicos =
            TipoServico.findAll();

        render(solicitacao, tiposServicos);
    }

    // CONTROLE DE ACESSO À SOLICITAÇÃO

    private static boolean podeAcessar(
            Solicitacao solicitacao) {

        if (solicitacao == null) {
            return false;
        }

        if (Seguranca.temPerfil("ADMINISTRADOR")) {
            return true;
        }

        String email = session.get("usuarioLogado");

        return Seguranca.temPerfil("SOLICITANTE")
            && email != null
            && email.equals(solicitacao.emailSolicitante);
    }

    // EDIÇÃO DE SOLICITAÇÃO

    public static void editar(Long id) {

        if (!Seguranca.temPerfil("SOLICITANTE")) {
            listarSemFiltros();
            return;
        }

        Solicitacao solicitacao =
            id == null ? null : Solicitacao.findById(id);

        if (!podeAcessar(solicitacao)) {

            flash.error(
                "VOCÊ NÃO POSSUI PERMISSÃO PARA ACESSAR ESTA SOLICITAÇÃO!"
            );

            listarSemFiltros();
            return;
        }

        if (solicitacao.status != Status.ABERTA) {

            flash.error(
                "APENAS SOLICITAÇÕES ABERTAS PODEM SER EDITADAS!"
            );

            listarSemFiltros();
            return;
        }

        List<TipoServico> tiposServicos =
            TipoServico.findAll();

        renderTemplate(
            "Solicitacoes/form.html",
            solicitacao,
            tiposServicos
        );
    }

    // LISTAGEM DE SOLICITAÇÕES

    public static void listar(
            String termo,
            String protocolo,
            String statusFiltro,
            String prioridadeFiltro,
            Long tipoServicoId) {

        String perfil = session.get("perfilUsuario");

        // FILTRO POR NOME EXCLUSIVO DO ADMINISTRADOR

        if (!Seguranca.temPerfil("ADMINISTRADOR")) {
            termo = null;
        }

        boolean apenasAtivas =
            !"SOLICITANTE".equals(perfil);

        List<Solicitacao> solicitacoes =
            pesquisarSolicitacoes(
                termo,
                protocolo,
                statusFiltro,
                prioridadeFiltro,
                tipoServicoId,
                apenasAtivas,
                false
            );

        String mensagemPesquisa = null;

        boolean possuiFiltros =
            (termo != null && !termo.trim().isEmpty())
            || (protocolo != null
                && !protocolo.trim().isEmpty())
            || (statusFiltro != null
                && !statusFiltro.trim().isEmpty())
            || (prioridadeFiltro != null
                && !prioridadeFiltro.trim().isEmpty())
            || tipoServicoId != null;

        if (solicitacoes.isEmpty() && possuiFiltros) {

            mensagemPesquisa =
                "NENHUMA SOLICITAÇÃO ENCONTRADA COM OS FILTROS INFORMADOS.";
        }

        List<TipoServico> tiposServicos =
            TipoServico.findAll();

        boolean exibindoHistorico = false;

        renderTemplate(
            "Solicitacoes/listar.html",
            solicitacoes,
            termo,
            protocolo,
            statusFiltro,
            prioridadeFiltro,
            tipoServicoId,
            tiposServicos,
            mensagemPesquisa,
            exibindoHistorico
        );
    }

    // HISTÓRICO DE SOLICITAÇÕES

    public static void historico(
            String termo,
            String protocolo,
            String statusFiltro,
            String prioridadeFiltro,
            Long tipoServicoId) {

        // FILTRO POR NOME EXCLUSIVO DO ADMINISTRADOR

        if (!Seguranca.temPerfil("ADMINISTRADOR")) {
            termo = null;
        }

        List<Solicitacao> solicitacoes =
            pesquisarSolicitacoes(
                termo,
                protocolo,
                statusFiltro,
                prioridadeFiltro,
                tipoServicoId,
                false,
                true
            );

        String mensagemPesquisa = null;

        boolean possuiFiltros =
            (termo != null && !termo.trim().isEmpty())
            || (protocolo != null
                && !protocolo.trim().isEmpty())
            || (statusFiltro != null
                && !statusFiltro.trim().isEmpty())
            || (prioridadeFiltro != null
                && !prioridadeFiltro.trim().isEmpty())
            || tipoServicoId != null;

        if (solicitacoes.isEmpty() && possuiFiltros) {

            mensagemPesquisa =
                "NENHUMA SOLICITAÇÃO ENCONTRADA NO HISTÓRICO COM OS FILTROS INFORMADOS.";
        }

        List<TipoServico> tiposServicos =
            TipoServico.findAll();

        boolean exibindoHistorico = true;

        renderTemplate(
            "Solicitacoes/listar.html",
            solicitacoes,
            termo,
            protocolo,
            statusFiltro,
            prioridadeFiltro,
            tipoServicoId,
            tiposServicos,
            mensagemPesquisa,
            exibindoHistorico
        );
    }

    // PESQUISA AJAX

    public static void buscarAjax(
            String termo,
            String protocolo,
            String statusFiltro,
            String prioridadeFiltro,
            Long tipoServicoId,
            boolean exibindoHistorico) {

        String perfil = session.get("perfilUsuario");

        // FILTRO POR NOME EXCLUSIVO DO ADMINISTRADOR

        if (!Seguranca.temPerfil("ADMINISTRADOR")) {
            termo = null;
        }

        boolean apenasAtivas =
            !exibindoHistorico
            && !"SOLICITANTE".equals(perfil);

        List<Solicitacao> solicitacoes =
            pesquisarSolicitacoes(
                termo,
                protocolo,
                statusFiltro,
                prioridadeFiltro,
                tipoServicoId,
                apenasAtivas,
                exibindoHistorico
            );

        List<Map<String, Object>> resultado =
            new ArrayList<Map<String, Object>>();

        SimpleDateFormat formatoData =
            new SimpleDateFormat("dd/MM/yyyy");

        for (Solicitacao solicitacao : solicitacoes) {

            Map<String, Object> item =
                new LinkedHashMap<String, Object>();

            item.put("id", solicitacao.id);

            item.put("protocolo", solicitacao.protocolo);

            item.put("solicitante", solicitacao.solicitante);

            item.put("local", solicitacao.local);

            item.put(
                "tipoServico",
                solicitacao.tipoServico == null
                    ? "NÃO INFORMADO"
                    : solicitacao.tipoServico.nome
            );

            item.put(
                "status",
                solicitacao.status == null
                    ? "NÃO INFORMADO"
                    : solicitacao.status.name()
            );

            item.put(
                "prioridade",
                solicitacao.prioridade == null
                    ? "NÃO INFORMADA"
                    : solicitacao.prioridade.name()
            );

            item.put(
                "prazoEstimado",
                solicitacao.prazoEstimado == null
                    ? "NÃO DEFINIDO"
                    : formatoData.format(
                        solicitacao.prazoEstimado
                    )
            );

            resultado.add(item);
        }

        renderJSON(resultado);
    }

    // PESQUISA COM FILTROS E CONTROLE DE PROPRIEDADE

    private static List<Solicitacao> pesquisarSolicitacoes(
            String termo,
            String protocolo,
            String statusFiltro,
            String prioridadeFiltro,
            Long tipoServicoId,
            boolean apenasAtivas,
            boolean apenasHistorico) {

        StringBuilder consulta =
            new StringBuilder("1 = 1");

        List<Object> parametros =
            new ArrayList<Object>();

        // RESTRIÇÃO POR E-MAIL INSTITUCIONAL

        if (Seguranca.temPerfil("SOLICITANTE")) {

            String email =
                session.get("usuarioLogado");

            if (email == null
                    || email.trim().isEmpty()) {

                return new ArrayList<Solicitacao>();
            }

            int posicao = parametros.size() + 1;

            consulta.append(
                " and emailSolicitante = ?" + posicao
            );

            parametros.add(email);

        } else if (!Seguranca.temPerfil("ADMINISTRADOR")) {

            return new ArrayList<Solicitacao>();
        }

        // FILTRO DE SOLICITAÇÕES ENCERRADAS

        if (apenasHistorico) {

            int primeiraPosicao =
                parametros.size() + 1;

            int segundaPosicao =
                primeiraPosicao + 1;

            consulta.append(
                " and (status = ?" + primeiraPosicao
                + " or status = ?" + segundaPosicao + ")"
            );

            parametros.add(Status.FINALIZADA);

            parametros.add(Status.CANCELADA);

        } else if (apenasAtivas) {

            int primeiraPosicao =
                parametros.size() + 1;

            int segundaPosicao =
                primeiraPosicao + 1;

            consulta.append(
                " and (status = ?" + primeiraPosicao
                + " or status = ?" + segundaPosicao + ")"
            );

            parametros.add(Status.ABERTA);

            parametros.add(Status.EM_ANDAMENTO);
        }

        // FILTRO POR SOLICITANTE
        // EXCLUSIVO DO ADMINISTRADOR

        if (Seguranca.temPerfil("ADMINISTRADOR")
                && termo != null
                && !termo.trim().isEmpty()) {

            int posicao = parametros.size() + 1;

            consulta.append(
                " and lower(solicitante) like ?" + posicao
            );

            parametros.add(
                "%" + termo.trim()
                    .toLowerCase(Locale.ROOT) + "%"
            );
        }

        // FILTRO POR PROTOCOLO

        if (protocolo != null
                && !protocolo.trim().isEmpty()) {

            int posicao = parametros.size() + 1;

            consulta.append(
                " and lower(protocolo) like ?" + posicao
            );

            parametros.add(
                "%" + protocolo.trim()
                    .toLowerCase(Locale.ROOT) + "%"
            );
        }

        // FILTRO POR STATUS

        if (statusFiltro != null
                && !statusFiltro.trim().isEmpty()) {

            try {

                Status statusSelecionado =
                    Status.valueOf(statusFiltro.trim());

                int posicao = parametros.size() + 1;

                consulta.append(
                    " and status = ?" + posicao
                );

                parametros.add(statusSelecionado);

            } catch (IllegalArgumentException e) {

                return new ArrayList<Solicitacao>();
            }
        }

        // FILTRO POR PRIORIDADE

        if (prioridadeFiltro != null
                && !prioridadeFiltro.trim().isEmpty()) {

            try {

                Prioridade prioridadeSelecionada =
                    Prioridade.valueOf(
                        prioridadeFiltro.trim()
                    );

                int posicao = parametros.size() + 1;

                consulta.append(
                    " and prioridade = ?" + posicao
                );

                parametros.add(prioridadeSelecionada);

            } catch (IllegalArgumentException e) {

                return new ArrayList<Solicitacao>();
            }
        }

        // FILTRO POR TIPO DE SERVIÇO

        if (tipoServicoId != null) {

            int posicao = parametros.size() + 1;

            consulta.append(
                " and tipoServico.id = ?" + posicao
            );

            parametros.add(tipoServicoId);
        }

        consulta.append(" order by id desc");

        return Solicitacao.find(
            consulta.toString(),
            parametros.toArray()
        ).fetch();
    }

    // LISTAGEM SEM FILTROS

    private static void listarSemFiltros() {

        listar(null, null, null, null, null);
    }

    // DETALHAMENTO DA SOLICITAÇÃO

    public static void detalhar(Long id) {

        Solicitacao solicitacao =
            id == null ? null : Solicitacao.findById(id);

        if (!podeAcessar(solicitacao)) {

            flash.error(
                "VOCÊ NÃO POSSUI PERMISSÃO PARA ACESSAR ESTA SOLICITAÇÃO!"
            );

            listarSemFiltros();
            return;
        }

        List<HistoricoSolicitacao> linhaDoTempo =
            HistoricoSolicitacao.find(
                "solicitacao = ?1 order by dataHora desc",
                solicitacao
            ).fetch();

        renderTemplate(
            "Solicitacoes/detalhar.html",
            solicitacao,
            linhaDoTempo
        );
    }

    // CADASTRO E EDIÇÃO DE SOLICITAÇÕES

    public static void salvar(
            Long id,
            String local,
            String descricao,
            Long tipoServicoId,
            Prioridade prioridade) {

        if (!Seguranca.temPerfil("SOLICITANTE")) {

            listarSemFiltros();
            return;
        }

        if (!"POST".equals(request.method)) {

            forbidden();
            return;
        }

        checkAuthenticity();

        // IDENTIFICAÇÃO DO ALUNO AUTENTICADO

        String email = session.get("usuarioLogado");

        Pessoa aluno = Pessoa.find(
            "email", email
        ).first();

        if (aluno == null
                || aluno.nome == null
                || aluno.nome.trim().length() < 3
                || aluno.nome.trim().length() > 150) {

            session.clear();

            flash.error(
                "NÃO FOI POSSÍVEL IDENTIFICAR O SOLICITANTE!"
            );

            Logins.form();
            return;
        }

        // VERIFICAÇÃO DA PROPRIEDADE NA EDIÇÃO

        Solicitacao existente = null;

        if (id != null) {

            existente = Solicitacao.findById(id);

            if (!podeAcessar(existente)) {

                flash.error(
                    "VOCÊ NÃO POSSUI PERMISSÃO PARA EDITAR ESTA SOLICITAÇÃO!"
                );

                listarSemFiltros();
                return;
            }

            if (existente.status != Status.ABERTA) {

                flash.error(
                    "APENAS SOLICITAÇÕES ABERTAS PODEM SER EDITADAS!"
                );

                listarSemFiltros();
                return;
            }
        }

        // PREPARAÇÃO DOS DADOS

        Solicitacao solicitacao = new Solicitacao();

        solicitacao.id = id;

        solicitacao.solicitante = aluno.nome.trim();

        solicitacao.emailSolicitante = aluno.email;

        solicitacao.local =
            local == null ? "" : local.trim();

        solicitacao.descricao =
            descricao == null ? "" : descricao.trim();

        solicitacao.prioridade =
            prioridade == null
                ? Prioridade.MEDIA
                : prioridade;

        solicitacao.status = Status.ABERTA;

        // VALIDAÇÃO DO LOCAL

        if (solicitacao.local.length() < 3) {

            validation.addError(
                "solicitacao.local",
                "INFORME UM LOCAL COM PELO MENOS 3 CARACTERES!"
            );

        } else if (solicitacao.local.length() > 200) {

            validation.addError(
                "solicitacao.local",
                "O LOCAL NÃO PODE ULTRAPASSAR 200 CARACTERES!"
            );
        }

        // VALIDAÇÃO DA DESCRIÇÃO

        if (solicitacao.descricao.length() < 5) {

            validation.addError(
                "solicitacao.descricao",
                "INFORME UMA DESCRIÇÃO COM PELO MENOS 5 CARACTERES!"
            );

        } else if (solicitacao.descricao.length() > 5000) {

            validation.addError(
                "solicitacao.descricao",
                "A DESCRIÇÃO NÃO PODE ULTRAPASSAR 5000 CARACTERES!"
            );
        }

        // VALIDAÇÃO DO TIPO DE SERVIÇO

        TipoServico tipoValido = null;

        if (tipoServicoId != null) {

            tipoValido =
                TipoServico.findById(tipoServicoId);
        }

        if (tipoValido == null) {

            validation.addError(
                "solicitacao.tipoServico",
                "SELECIONE UM TIPO DE SERVIÇO VÁLIDO!"
            );
        }

        solicitacao.tipoServico = tipoValido;

        // VERIFICAÇÃO DOS ERROS

        if (validation.hasErrors()) {

            List<TipoServico> tiposServicos =
                TipoServico.findAll();

            renderTemplate(
                "Solicitacoes/form.html",
                solicitacao,
                tiposServicos
            );

            return;
        }

        // SALVAR ALTERAÇÕES

        if (existente != null) {

            existente.local = solicitacao.local;

            existente.descricao = solicitacao.descricao;

            existente.tipoServico = tipoValido;

            existente.prioridade =
                solicitacao.prioridade;

            existente.save();

            registrarEvento(
                existente,
                "DADOS DA SOLICITAÇÃO ALTERADOS",
                existente.status,
                existente.status
            );

            flash.success(
                "SOLICITAÇÃO ALTERADA COM SUCESSO!"
            );

            listarSemFiltros();
            return;
        }

        // SALVAR NOVA SOLICITAÇÃO

        solicitacao.prazoEstimado = null;

        solicitacao.servicoRealizado = null;

        solicitacao.observacoesConclusao = null;

        solicitacao.dataConclusao = null;

        solicitacao.protocolo = null;

        solicitacao.save();

        solicitacao.protocolo =
            gerarProtocolo(solicitacao.id);

        solicitacao.save();

        registrarEvento(
            solicitacao,
            "SOLICITAÇÃO CADASTRADA",
            null,
            solicitacao.status
        );

        flash.success(
            "SOLICITAÇÃO CADASTRADA COM SUCESSO!"
        );

        listarSemFiltros();
    }

    // INICIAR ATENDIMENTO

    @Administrador
    public static void iniciar(Long id) {

        if (!Seguranca.temPerfil("ADMINISTRADOR")) {

            listarSemFiltros();
            return;
        }

        Solicitacao solicitacao =
            id == null ? null : Solicitacao.findById(id);

        if (solicitacao == null
                || solicitacao.status != Status.ABERTA) {

            listarSemFiltros();
            return;
        }

        Status statusAnterior = solicitacao.status;

        solicitacao.status = Status.EM_ANDAMENTO;

        solicitacao.save();

        registrarEvento(
            solicitacao,
            "ATENDIMENTO INICIADO",
            statusAnterior,
            solicitacao.status
        );

        flash.success(
            "ATENDIMENTO INICIADO COM SUCESSO!"
        );

        listarSemFiltros();
    }

    // FORMULÁRIO DE FINALIZAÇÃO

    @Administrador
    public static void finalizar(Long id) {

        if (!Seguranca.temPerfil("ADMINISTRADOR")) {

            listarSemFiltros();
            return;
        }

        Solicitacao solicitacao =
            id == null ? null : Solicitacao.findById(id);

        if (solicitacao == null) {

            flash.error(
                "SOLICITAÇÃO NÃO ENCONTRADA!"
            );

            listarSemFiltros();
            return;
        }

        if (solicitacao.status != Status.EM_ANDAMENTO) {

            flash.error(
                "APENAS SOLICITAÇÕES EM ANDAMENTO PODEM SER FINALIZADAS!"
            );

            listarSemFiltros();
            return;
        }

        renderTemplate(
            "Solicitacoes/finalizar.html",
            solicitacao
        );
    }

    // SALVAR CONCLUSÃO DO ATENDIMENTO

    @Administrador
    public static void salvarConclusao(
            Long id,
            String servicoRealizado,
            String observacoesConclusao) {

        if (!Seguranca.temPerfil("ADMINISTRADOR")) {

            listarSemFiltros();
            return;
        }

        Solicitacao solicitacao =
            id == null ? null : Solicitacao.findById(id);

        if (solicitacao == null) {

            flash.error(
                "SOLICITAÇÃO NÃO ENCONTRADA!"
            );

            listarSemFiltros();
            return;
        }

        if (solicitacao.status != Status.EM_ANDAMENTO) {

            flash.error(
                "APENAS SOLICITAÇÕES EM ANDAMENTO PODEM SER FINALIZADAS!"
            );

            listarSemFiltros();
            return;
        }

        if (servicoRealizado == null
                || servicoRealizado.trim().length() < 5) {

            flash.error(
                "DESCREVA O SERVIÇO REALIZADO COM PELO MENOS 5 CARACTERES!"
            );

            finalizar(id);
            return;
        }

        if (servicoRealizado.trim().length() > 5000) {

            flash.error(
                "A DESCRIÇÃO DO SERVIÇO NÃO PODE ULTRAPASSAR 5000 CARACTERES!"
            );

            finalizar(id);
            return;
        }

        if (observacoesConclusao != null
                && observacoesConclusao.trim().length()
                    > 5000) {

            flash.error(
                "AS OBSERVAÇÕES NÃO PODEM ULTRAPASSAR 5000 CARACTERES!"
            );

            finalizar(id);
            return;
        }

        Status statusAnterior = solicitacao.status;

        solicitacao.servicoRealizado =
            servicoRealizado.trim();

        solicitacao.observacoesConclusao =
            observacoesConclusao == null
                ? null
                : observacoesConclusao.trim();

        solicitacao.dataConclusao = new Date();

        solicitacao.status = Status.FINALIZADA;

        solicitacao.save();

        registrarEvento(
            solicitacao,
            "SOLICITAÇÃO FINALIZADA COM REGISTRO DO SERVIÇO REALIZADO",
            statusAnterior,
            solicitacao.status
        );

        flash.success(
            "SOLICITAÇÃO FINALIZADA COM SUCESSO!"
        );

        listarSemFiltros();
    }

    // CANCELAR SOLICITAÇÃO

    public static void cancelar(Long id) {

        if (!Seguranca.temAlgumPerfil(
                "SOLICITANTE", "ADMINISTRADOR")) {

            listarSemFiltros();
            return;
        }

        Solicitacao solicitacao =
            id == null ? null : Solicitacao.findById(id);

        if (!podeAcessar(solicitacao)) {

            flash.error(
                "VOCÊ NÃO POSSUI PERMISSÃO PARA CANCELAR ESTA SOLICITAÇÃO!"
            );

            listarSemFiltros();
            return;
        }

        if (solicitacao.status != Status.ABERTA) {

            flash.error(
                "APENAS SOLICITAÇÕES ABERTAS PODEM SER CANCELADAS!"
            );

            listarSemFiltros();
            return;
        }

        Status statusAnterior = solicitacao.status;

        solicitacao.status = Status.CANCELADA;

        solicitacao.save();

        registrarEvento(
            solicitacao,
            "SOLICITAÇÃO CANCELADA",
            statusAnterior,
            solicitacao.status
        );

        flash.success(
            "SOLICITAÇÃO CANCELADA COM SUCESSO!"
        );

        listarSemFiltros();
    }

    // FORMULÁRIO DE DEFINIÇÃO DE PRAZO

    @Administrador
    public static void definirPrazo(Long id) {

        if (!Seguranca.temPerfil("ADMINISTRADOR")) {

            listarSemFiltros();
            return;
        }

        Solicitacao solicitacao =
            id == null ? null : Solicitacao.findById(id);

        if (solicitacao == null) {

            flash.error(
                "SOLICITAÇÃO NÃO ENCONTRADA!"
            );

            listarSemFiltros();
            return;
        }

        if (solicitacao.status == Status.FINALIZADA
                || solicitacao.status == Status.CANCELADA) {

            flash.error(
                "NÃO É POSSÍVEL ALTERAR O PRAZO DE UMA SOLICITAÇÃO ENCERRADA!"
            );

            listarSemFiltros();
            return;
        }

        renderTemplate(
            "Solicitacoes/definirPrazo.html",
            solicitacao
        );
    }

    // SALVAR PRAZO ESTIMADO

    @Administrador
    public static void salvarPrazo(
            Long id,
            String prazo) {

        if (!Seguranca.temPerfil("ADMINISTRADOR")) {

            listarSemFiltros();
            return;
        }

        Solicitacao solicitacao =
            id == null ? null : Solicitacao.findById(id);

        if (solicitacao == null) {

            flash.error(
                "SOLICITAÇÃO NÃO ENCONTRADA!"
            );

            listarSemFiltros();
            return;
        }

        if (solicitacao.status == Status.FINALIZADA
                || solicitacao.status == Status.CANCELADA) {

            flash.error(
                "NÃO É POSSÍVEL ALTERAR O PRAZO DE UMA SOLICITAÇÃO ENCERRADA!"
            );

            listarSemFiltros();
            return;
        }

        if (prazo == null || prazo.trim().isEmpty()) {

            flash.error(
                "INFORME UMA DATA PARA O PRAZO!"
            );

            definirPrazo(id);
            return;
        }

        try {

            SimpleDateFormat formato =
                new SimpleDateFormat("yyyy-MM-dd");

            formato.setLenient(false);

            Date dataPrazo = formato.parse(prazo);

            Calendar hoje = Calendar.getInstance();

            hoje.set(Calendar.HOUR_OF_DAY, 0);

            hoje.set(Calendar.MINUTE, 0);

            hoje.set(Calendar.SECOND, 0);

            hoje.set(Calendar.MILLISECOND, 0);

            if (dataPrazo.before(hoje.getTime())) {

                flash.error(
                    "O PRAZO NÃO PODE SER ANTERIOR À DATA ATUAL!"
                );

                definirPrazo(id);
                return;
            }

            solicitacao.prazoEstimado = dataPrazo;

            solicitacao.save();

            registrarEvento(
                solicitacao,
                "PRAZO ESTIMADO DEFINIDO OU ALTERADO PARA "
                    + new SimpleDateFormat("dd/MM/yyyy")
                        .format(dataPrazo),
                solicitacao.status,
                solicitacao.status
            );

            flash.success(
                "PRAZO ESTIMADO SALVO COM SUCESSO!"
            );

            listarSemFiltros();

        } catch (ParseException e) {

            flash.error("DATA INVÁLIDA!");

            definirPrazo(id);

        }
    }

    // GERAR PROTOCOLO SIGE

    private static String gerarProtocolo(Long id) {

        int ano =
            Calendar.getInstance().get(Calendar.YEAR);

        return String.format(
            Locale.ROOT,
            "SIGE-%d-%04d",
            ano,
            id
        );
    }

    // REGISTRAR EVENTOS NA LINHA DO TEMPO

    private static void registrarEvento(
            Solicitacao solicitacao,
            String evento,
            Status anterior,
            Status novoStatus) {

        HistoricoSolicitacao registro =
            new HistoricoSolicitacao();

        registro.solicitacao = solicitacao;

        registro.evento = evento;

        registro.statusAnterior =
            anterior == null
                ? null
                : anterior.name();

        registro.statusNovo =
            novoStatus == null
                ? null
                : novoStatus.name();

        registro.responsavel =
            session.get("usuarioLogado");

        registro.save();
    }
}

