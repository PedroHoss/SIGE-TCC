
package controllers;

import models.Pessoa;

import play.mvc.Controller;

public class Logins extends Controller {

    public static void form() {

        render();
    }

    public static void logar(
            String email,
            String senha) {

        if (!"POST".equals(request.method)) {

            forbidden();
            return;
        }

        checkAuthenticity();

        email = Pessoa.normalizarEmail(email);

        if (email.isEmpty()
                || senha == null
                || senha.trim().isEmpty()
                || senha.length() > 128) {

            flash.error(
                "E-MAIL OU SENHA INVÁLIDOS. TENTE NOVAMENTE!"
            );

            form();
            return;
        }

        Pessoa pessoa = Pessoa.buscarUsuario(
            email,
            senha
        );

        if (pessoa == null) {

            flash.error(
                "E-MAIL OU SENHA INVÁLIDOS. TENTE NOVAMENTE!"
            );

            form();
            return;
        }

        session.clear();

        session.put(
            "usuarioLogado",
            pessoa.email
        );

        session.put(
            "perfilUsuario",
            pessoa.perfil.name()
        );

        session.put(
            "nomeUsuario",
            pessoa.nome
        );

        flash.success(
            "LOGIN REALIZADO COM SUCESSO!"
        );

        Solicitacoes.listar(
            null, null, null, null, null
        );
    }

    public static void sair() {

        session.clear();

        flash.success(
            "SESSÃO ENCERRADA COM SUCESSO!"
        );

        form();
    }
}