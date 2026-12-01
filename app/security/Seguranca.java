
package security;

import controllers.Logins;
import controllers.Solicitacoes;

import models.Perfil;
import models.Pessoa;
import models.StatusPessoa;

import play.mvc.Before;
import play.mvc.Controller;

public class Seguranca extends Controller {

    @Before
    static void auth() {

        String usuarioLogado =
            session.get("usuarioLogado");

        String perfilUsuario =
            session.get("perfilUsuario");

        boolean usuarioValido =
            usuarioLogado != null
            && !usuarioLogado.trim().isEmpty();

        boolean perfilValido =
            Perfil.SOLICITANTE.name().equals(perfilUsuario)
            || Perfil.ADMINISTRADOR.name().equals(perfilUsuario);

        Pessoa pessoa = usuarioValido

            ? Pessoa.find(
                "email", usuarioLogado
            ).first()

            : null;

        if (!usuarioValido
                || !perfilValido
                || pessoa == null
                || pessoa.status != StatusPessoa.ATIVO
                || pessoa.perfil == null
                || !pessoa.perfil.name().equals(perfilUsuario)) {

            session.clear();

            flash.error(
                "RESTRITO PARA USUÁRIOS AUTENTICADOS!"
            );

            Logins.form();
            return;
        }

        boolean dominioValido =

            (pessoa.perfil == Perfil.SOLICITANTE
                && Pessoa.emailAlunoValido(pessoa.email))

            ||

            (pessoa.perfil == Perfil.ADMINISTRADOR
                && Pessoa.emailAdminValido(pessoa.email));

        if (!dominioValido) {

            session.clear();

            flash.error(
                "USUÁRIO SEM PERMISSÃO DE ACESSO!"
            );

            Logins.form();
        }
    }


    @Before
    static void verificarAdministrador() {

        Administrador anotacaoAdministrador =
            getActionAnnotation(Administrador.class);

        if (anotacaoAdministrador == null) {

            return;
        }

        if (!temPerfil("ADMINISTRADOR")) {

            Solicitacoes.listar(
                null, null, null, null, null
            );

            return;
        }
    }


    public static boolean temPerfil(String perfil) {

        if (perfil == null) {

            return false;
        }

        String usuarioLogado =
            session.get("usuarioLogado");

        String perfilUsuario =
            session.get("perfilUsuario");

        if (usuarioLogado == null
                || usuarioLogado.trim().isEmpty()
                || perfilUsuario == null) {

            return false;
        }

        return perfil.equals(perfilUsuario);
    }


    public static boolean temAlgumPerfil(
            String... perfis) {

        if (perfis == null || perfis.length == 0) {

            return false;
        }

        for (String perfil : perfis) {

            if (temPerfil(perfil)) {

                return true;
            }
        }

        return false;
    }
}