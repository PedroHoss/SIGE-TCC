
package models;

import java.util.Date;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.ManyToOne;
import javax.persistence.Column;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import play.data.validation.MinSize;
import play.data.validation.MaxSize;
import play.data.validation.Required;
import play.db.jpa.Model;

@Entity
public class Solicitacao extends Model {

    @Required
    @MinSize(3)
    @MaxSize(150)
    public String solicitante;

    @Column(length = 150)
    public String emailSolicitante;

    @Required
    @MinSize(3)
    @MaxSize(200)
    public String local;

    @Required
    @MinSize(5)
    @MaxSize(5000)
    @Column(length = 5000)
    public String descricao;

    @Required
    @ManyToOne
    public TipoServico tipoServico;

    @Enumerated(EnumType.STRING)
    public Status status;

    @Enumerated(EnumType.STRING)
    public Prioridade prioridade;

    @Column(unique = true)
    public String protocolo;

    @Temporal(TemporalType.DATE)
    public Date prazoEstimado;

    @Column(length = 5000)
    public String servicoRealizado;

    @Column(length = 5000)
    public String observacoesConclusao;

    @Temporal(TemporalType.TIMESTAMP)
    public Date dataConclusao;

    public Solicitacao() {

        this.status = Status.ABERTA;
        this.prioridade = Prioridade.MEDIA;
    }

    @Transient
    public long getDiasRestantes() {

        if (prazoEstimado == null) {

            return 0;
        }

        Calendar hoje = Calendar.getInstance();

        Calendar prazo = Calendar.getInstance();

        prazo.setTime(prazoEstimado);

        Calendar dataHoje = Calendar.getInstance();

        dataHoje.clear();

        dataHoje.set(
            hoje.get(Calendar.YEAR),
            hoje.get(Calendar.MONTH),
            hoje.get(Calendar.DAY_OF_MONTH),
            12, 0, 0
        );

        Calendar dataPrazo = Calendar.getInstance();

        dataPrazo.clear();

        dataPrazo.set(
            prazo.get(Calendar.YEAR),
            prazo.get(Calendar.MONTH),
            prazo.get(Calendar.DAY_OF_MONTH),
            12, 0, 0
        );

        long diferenca =
            dataPrazo.getTimeInMillis()
            - dataHoje.getTimeInMillis();

        return TimeUnit.MILLISECONDS.toDays(diferenca);
    }

    @Transient
    public long getDiasAtraso() {

        if (prazoEstimado == null
                || status == Status.FINALIZADA
                || status == Status.CANCELADA) {

            return 0;
        }

        long diasRestantes = getDiasRestantes();

        if (diasRestantes < 0) {

            return -diasRestantes;
        }

        return 0;
    }

    @Transient
    public String getSituacaoPrazo() {

        if (status == Status.FINALIZADA) {

            return "FINALIZADA";
        }

        if (status == Status.CANCELADA) {

            return "CANCELADA";
        }

        if (prazoEstimado == null) {

            return "NÃO DEFINIDO";
        }

        long diasRestantes = getDiasRestantes();

        if (diasRestantes < 0) {

            return "ATRASADO";
        }

        if (diasRestantes == 0) {

            return "VENCE HOJE";
        }

        if (diasRestantes == 1) {

            return "VENCE AMANHÃ";
        }

        return "DENTRO DO PRAZO";
    }
}
