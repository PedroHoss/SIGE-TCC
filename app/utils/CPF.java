package utils;

public final class CPF {

    private CPF() {
    }


    // REMOVER FORMATAÇÃO

    public static String normalizar(String cpf) {

        return cpf == null
            ? ""
            : cpf.replace(".", "")
                 .replace("-", "")
                 .trim();
    }


    // VALIDAR CPF

    public static boolean validar(String cpf) {

        cpf = normalizar(cpf);


        if (!cpf.matches("[0-9]{11}")) {

            return false;
        }


        // REJEITAR NÚMEROS REPETIDOS

        if (cpf.matches("([0-9])\\1{10}")) {

            return false;
        }


        int soma = 0;


        // PRIMEIRO DÍGITO VERIFICADOR

        for (int i = 0; i < 9; i++) {

            soma +=
                (cpf.charAt(i) - '0') * (10 - i);
        }


        int primeiroDigito = 11 - (soma % 11);

        if (primeiroDigito >= 10) {

            primeiroDigito = 0;
        }


        if (primeiroDigito != cpf.charAt(9) - '0') {

            return false;
        }


        // SEGUNDO DÍGITO VERIFICADOR

        soma = 0;

        for (int i = 0; i < 10; i++) {

            soma +=
                (cpf.charAt(i) - '0') * (11 - i);
        }


        int segundoDigito = 11 - (soma % 11);

        if (segundoDigito >= 10) {

            segundoDigito = 0;
        }


        return segundoDigito == cpf.charAt(10) - '0';
    }
}