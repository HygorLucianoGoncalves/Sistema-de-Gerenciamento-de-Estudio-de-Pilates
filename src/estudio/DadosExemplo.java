package estudio;

import estudio.modelo.Aluno;
import estudio.modelo.Equipamento;
import estudio.modelo.Estudio;
import estudio.modelo.Exercicio;
import estudio.modelo.GrupoMuscular;
import estudio.modelo.Instrutor;
import estudio.modelo.Nivel;
import estudio.modelo.RegraNegocioException;
import estudio.modelo.SessaoPilates;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;

/**
 * Cadastros fictícios para demonstrar o sistema. Usa os mesmos métodos do Estudio que as
 * telas usam, por isso as mesmas regras são aplicadas.
 */
public final class DadosExemplo {

    /** Construtor privado: a classe só tem um método estático e não é instanciada. */
    private DadosExemplo() {
        // Sem nada a preparar.
    }

    /**
     * Carrega 4 equipamentos, 4 exercícios, 2 instrutores, 2 alunos, 4 sessões e o plano de
     * uma aluna. As datas das sessões são calculadas a partir do dia atual. O usuário admin
     * não conta como cadastro.
     *
     * @param estudio estúdio que receberá os cadastros
     * @throws RegraNegocioException se já houver alunos, instrutores, exercícios ou
     *     equipamentos
     */
    public static void carregar(Estudio estudio) {
        if (!estudio.getAlunos().isEmpty() || !estudio.getInstrutores().isEmpty()
                || !estudio.getExercicios().isEmpty()
                || !estudio.getEquipamentos().isEmpty()) {
            throw new RegraNegocioException(
                    "Os dados de exemplo só podem ser carregados com o estúdio sem cadastros.");
        }

        estudio.adicionarEquipamento(new Equipamento("Reformer", 4));
        estudio.adicionarEquipamento(new Equipamento("Cadillac", 2));
        estudio.adicionarEquipamento(new Equipamento("Chair", 3));
        estudio.adicionarEquipamento(new Equipamento("Colchonete", 15));

        Exercicio cem = new Exercicio("The Hundred",
                "Deitado, bombear os braços enquanto sustenta o tronco.",
                GrupoMuscular.ABDOMEN, Nivel.INICIANTE);
        Exercicio ponte = new Exercicio("Shoulder Bridge",
                "Elevar o quadril com os pés apoiados no chão.",
                GrupoMuscular.GLUTEOS, Nivel.INICIANTE);
        Exercicio rollUp = new Exercicio("Roll Up",
                "Subir e descer o tronco, vértebra por vértebra.",
                GrupoMuscular.ABDOMEN, Nivel.INTERMEDIARIO);
        Exercicio teaser = new Exercicio("Teaser",
                "Equilíbrio em V, com pernas e tronco elevados.",
                GrupoMuscular.CORPO_INTEIRO, Nivel.AVANCADO);
        for (Exercicio exercicio : Arrays.asList(cem, ponte, rollUp, teaser)) {
            estudio.adicionarExercicio(exercicio);
        }

        Instrutor carla = new Instrutor("Carla Mendes", "000.000.001-00", "(61) 90000-0001",
                "carla@exemplo.com", "CREFITO 00001", "Reabilitação");
        Instrutor rafael = new Instrutor("Rafael Lima", "000.000.002-00", "(61) 90000-0002",
                "rafael@exemplo.com", "CREF 00002", "Pilates de solo");
        estudio.cadastrarInstrutor(carla);
        estudio.cadastrarInstrutor(rafael);

        Aluno marina = new Aluno("Marina Costa", "000.000.003-00", "(61) 90000-0003",
                "marina@exemplo.com", LocalDate.of(1990, 5, 12), Nivel.INICIANTE,
                "Postura", Collections.singletonList("Dor lombar"));
        Aluno paulo = new Aluno("Paulo Ribeiro", "000.000.004-00", "(61) 90000-0004",
                "paulo@exemplo.com", LocalDate.of(1984, 9, 3), Nivel.INTERMEDIARIO,
                "Condicionamento");
        estudio.cadastrarAluno(marina);
        estudio.cadastrarAluno(paulo);

        LocalDate hoje = LocalDate.now();

        // Marina: duas sessões realizadas, com um plano mais difícil na segunda.
        SessaoPilates primeira = new SessaoPilates(marina, carla, hoje.minusDays(14),
                LocalTime.of(9, 0), "Boa adaptação.");
        estudio.agendarSessao(primeira);
        estudio.atualizarPlano(carla, marina, Arrays.asList(cem, ponte),
                "Respeitar o limite da lombar.");
        estudio.realizarSessao(primeira);

        SessaoPilates segunda = new SessaoPilates(marina, carla, hoje.minusDays(7),
                LocalTime.of(9, 0), "Sem dor durante os exercícios.");
        estudio.agendarSessao(segunda);
        estudio.atualizarPlano(carla, marina, Arrays.asList(ponte, rollUp),
                "Progredir com calma.");
        estudio.realizarSessao(segunda);

        // Paulo: uma sessão cancelada e uma agendada.
        SessaoPilates cancelada = new SessaoPilates(paulo, rafael, hoje.minusDays(3),
                LocalTime.of(18, 0), "Aluno avisou que não viria.");
        estudio.agendarSessao(cancelada);
        estudio.cancelarSessao(cancelada);
        estudio.agendarSessao(new SessaoPilates(paulo, rafael, hoje.plusDays(2),
                LocalTime.of(18, 0)));
    }
}
