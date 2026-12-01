
package models;

import java.util.Locale;

import javax.persistence.*;

import play.data.validation.Required;
import play.db.jpa.Model;

import utils.Senhas;

@Entity
public class Pessoa extends Model {

    public static final String DOMINIO_ALUNO =
        "@escolar.edu.br";

    public static final String DOMINIO_ADMIN =
        "@escolar.admin.br";

    @Required
    @Column(nullable = false, unique = true, length = 150)
    public String email;

    @Column(unique = true, length = 11)
    public String cpf;

    @Required
    @Column(length = 150)
    public String nome;

    @Column(length = 8)
    public String cep;

    @Column(length = 150)
    public String cidade;

    @Column(length = 2)
    public String uf;

    @Required
    public String senha;

    @Required
    @Enumerated(EnumType.STRING)
    public Perfil perfil = Perfil.SOLICITANTE;

    @Required
    @Enumerated(EnumType.STRING)
    public StatusPessoa status = StatusPessoa.ATIVO;


    // NORMALIZAR E-MAIL

    public static String normalizarEmail(String email) {

        return email == null
            ? ""
            : email.trim().toLowerCase(Locale.ROOT);
    }


    // VALIDAR E-MAIL DO ALUNO

    public static boolean emailAlunoValido(String email) {

        email = normalizarEmail(email);

        return email.length() <= 150
            && email.matches(
                "[a-z0-9._%+\\-]+@escolar\\.edu\\.br"
            );
    }


    // VALIDAR E-MAIL DO ADMINISTRADOR

    public static boolean emailAdminValido(String email) {

        email = normalizarEmail(email);

        return email.length() <= 150
            && email.matches(
                "[a-z0-9._%+\\-]+@escolar\\.admin\\.br"
            );
    }


    // NORMALIZAR CEP

    public static String normalizarCEP(String cep) {

        return cep == null
            ? ""
            : cep.replace("-", "").trim();
    }


    // VALIDAR CEP

    public static boolean cepValido(String cep) {

        return normalizarCEP(cep).matches("[0-9]{8}");
    }


    // VERIFICAR EXISTÊNCIA DO USUÁRIO

    public static boolean existeUsuario(
            String email,
            String senha) {

        return buscarUsuario(email, senha) != null;
    }


    // AUTENTICAR USUÁRIO

    public static Pessoa buscarUsuario(
            String email,
            String senha) {

        if (email == null || senha == null) {

            return null;
        }

        email = normalizarEmail(email);

        Pessoa pessoa = Pessoa.find(
            "email = ?1 and status = ?2",
            email,
            StatusPessoa.ATIVO
        ).first();

        if (pessoa == null
                || !Senhas.verificar(senha, pessoa.senha)) {

            return null;
        }

        if (pessoa.perfil == Perfil.ADMINISTRADOR
                && emailAdminValido(pessoa.email)) {

            return pessoa;
        }

        if (pessoa.perfil == Perfil.SOLICITANTE
                && emailAlunoValido(pessoa.email)) {

            return pessoa;
        }

        return null;
    }
}