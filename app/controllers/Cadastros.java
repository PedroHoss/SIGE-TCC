package controllers;

import java.util.Locale;

import models.Pessoa;
import models.Perfil;
import models.StatusPessoa;

import play.mvc.Controller;

import utils.CPF;
import utils.Senhas;

public class Cadastros extends Controller {


    // FORMULÁRIO DE CADASTRO

    public static void form() {

        render();
    }


    // REALIZAR CADASTRO

    public static void salvar(
            String nome,
            String email,
            String cpf,
            String cep,
            String cidade,
            String uf,
            String senha,
            String confirmacao) {


        // SEGURANÇA DA REQUISIÇÃO

        if (!"POST".equals(request.method)) {

            forbidden();
            return;
        }

        checkAuthenticity();


        // NORMALIZAÇÃO DOS DADOS

        nome = nome == null
            ? ""
            : nome.trim();

        email = Pessoa.normalizarEmail(email);

        cpf = CPF.normalizar(cpf);

        cep = Pessoa.normalizarCEP(cep);

        cidade = cidade == null
            ? ""
            : cidade.trim();

        uf = uf == null
            ? ""
            : uf.trim().toUpperCase(Locale.ROOT);


        // VALIDAR NOME

        if (nome.length() < 3 || nome.length() > 150) {

            validation.addError(
                "nome",
                "INFORME UM NOME VÁLIDO!"
            );
        }


        // VALIDAR E-MAIL

        if (!Pessoa.emailAlunoValido(email)) {

            validation.addError(
                "email",
                "UTILIZE UM E-MAIL COM O DOMÍNIO "
                + "@escolar.edu.br!"
            );

        } else if (
            Pessoa.count("email = ?1", email) > 0
        ) {

            validation.addError(
                "email",
                "E-MAIL JÁ CADASTRADO!"
            );
        }


        // VALIDAR CPF

        if (!CPF.validar(cpf)) {

            validation.addError(
                "cpf",
                "INFORME UM CPF VÁLIDO!"
            );

        } else if (
            Pessoa.count("cpf = ?1", cpf) > 0
        ) {

            validation.addError(
                "cpf",
                "CPF JÁ CADASTRADO!"
            );
        }


        // VALIDAR CEP

        if (!Pessoa.cepValido(cep)) {

            validation.addError(
                "cep",
                "INFORME UM CEP VÁLIDO COM 8 DÍGITOS!"
            );
        }


        // VALIDAR CIDADE

        if (cidade.length() < 2
                || cidade.length() > 150) {

            validation.addError(
                "cidade",
                "INFORME UMA CIDADE VÁLIDA!"
            );
        }


        // VALIDAR UF

        if (!uf.matches(
            "AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|"
            + "MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|"
            + "SP|SE|TO"
        )) {

            validation.addError(
                "uf",
                "INFORME UMA UF VÁLIDA!"
            );
        }


        // VALIDAR SENHA

        if (senha == null
                || senha.length() < 6
                || senha.length() > 128) {

            validation.addError(
                "senha",
                "A SENHA DEVE TER ENTRE 6 E 128 CARACTERES!"
            );
        }


        // VALIDAR CONFIRMAÇÃO

        if (senha == null
                || confirmacao == null
                || !senha.equals(confirmacao)) {

            validation.addError(
                "confirmacao",
                "AS SENHAS NÃO COINCIDEM!"
            );
        }


        // RETORNAR ERROS AO FORMULÁRIO

        if (validation.hasErrors()) {

            renderTemplate(
                "Cadastros/form.html",
                nome,
                email,
                cpf,
                cep,
                cidade,
                uf
            );

            return;
        }


        // CRIAR ALUNO

        Pessoa aluno = new Pessoa();

        aluno.nome = nome;

        aluno.email = email;

        aluno.cpf = cpf;

        aluno.cep = cep;

        aluno.cidade = cidade;

        aluno.uf = uf;

        aluno.senha = Senhas.gerar(senha);

        aluno.perfil = Perfil.SOLICITANTE;

        aluno.status = StatusPessoa.ATIVO;


        // PERSISTIR CADASTRO

        aluno.save();


        // MENSAGEM DE SUCESSO

        flash.success(
            "CADASTRO REALIZADO COM SUCESSO! FAÇA SEU LOGIN."
        );

        Logins.form();
    }
}