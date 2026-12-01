package jobs;

import models.Perfil;
import models.Pessoa;
import models.StatusPessoa;
import models.TipoServico;

import utils.Senhas;

import play.jobs.Job;
import play.jobs.OnApplicationStart;

@OnApplicationStart
public class Inicializador extends Job {

	@Override
	public void doJob() {

		if (TipoServico.count() == 0) {

			String[] tipos = {

					"Manutenção elétrica",

					"Manutenção hidráulica",

					"Manutenção predial",

					"Manutenção de computadores",

					"Manutenção de equipamentos",

					"Limpeza",

					"Climatização",

					"Serviços gerais",

					"Outros" };

			for (String nome : tipos) {

				TipoServico tipo = new TipoServico();

				tipo.nome = nome;

				tipo.save();
			}
		}

		// CONTA ADMINISTRATIVA

		String emailAdmin = "admin@escolar.admin.br";

		if (Pessoa.find("email", emailAdmin).first() == null) {

			Pessoa admin = new Pessoa();

			admin.email = emailAdmin;

			admin.nome = "Administrador";

			admin.cpf = null;

			admin.senha = Senhas.gerar("admin123");

			admin.perfil = Perfil.ADMINISTRADOR;

			admin.status = StatusPessoa.ATIVO;

			admin.save();
		}
	}
}