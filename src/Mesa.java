public class Mesa {
    final static int PENSANDO = 1;
    final static int COMENDO = 2;
    final static int FOME = 3;
    final static int NR_FILOSOFOS = 5;
    final static int PRIMEIRO_FILOSOFO = 0;
    final static int ULTIMO_FILOSOFO = NR_FILOSOFOS - 1;

    boolean[] garfos = new boolean[NR_FILOSOFOS];
    int[] filosofos = new int[NR_FILOSOFOS];
    int[] tentativas = new int[NR_FILOSOFOS];
    int[] contador = new int[5];
    int[] tentativasTotal = new int[5]; // Total de tentativas ao longo do tempo

    private int contadorOperacoes = 0;
    private static final int IMPRIMIR_A_CADA = 50; // Imprime a cada 50 operações

    public Mesa() {
        // Inicializa todos com estado PENSANDO e garfos LIVRES
        for (int i = 0; i < 5; i++) {
            garfos[i] = true;           // Garfo LIVRE
            filosofos[i] = PENSANDO;     // Estado PENSANDO
            tentativas[i] = 0;
            tentativasTotal[i] = 0;
            contador[i] = 0;
        }
    }

    public synchronized void pegarGarfos(int filosofo) {
        filosofos[filosofo] = FOME;

        while (filosofos[aEsquerda(filosofo)] == COMENDO ||
                filosofos[aDireita(filosofo)] == COMENDO) {
            try {
                tentativas[filosofo]++;
                tentativasTotal[filosofo]++;
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        tentativas[filosofo] = 0;
        garfos[garfoEsquerdo(filosofo)] = false;  // Garfo OCUPADO
        garfos[garfoDireito(filosofo)] = false;   // Garfo OCUPADO
        filosofos[filosofo] = COMENDO;
        contador[filosofo]++;

        // Imprime a cada N operações
        contadorOperacoes++;
        if (contadorOperacoes % IMPRIMIR_A_CADA == 0) {
            System.out.println("\n========== Operação #" + contadorOperacoes + " ==========");
            imprimeEstadosFilosofos();
            imprimeGarfos();
            imprimeQuemEstaUsandoGarfos();
            System.out.println();
        }
    }

    public synchronized void returningGarfos(int filosofo) {
        garfos[garfoEsquerdo(filosofo)] = true;   // Libera garfo
        garfos[garfoDireito(filosofo)] = true;    // Libera garfo

        if (filosofos[aEsquerda(filosofo)] == FOME ||
                filosofos[aDireita(filosofo)] == FOME) {
            notifyAll();
        }

        filosofos[filosofo] = PENSANDO;
    }

    public int aDireita(int filosofo) {
        int direito;
        if (filosofo == ULTIMO_FILOSOFO) {
            direito = PRIMEIRO_FILOSOFO;
        } else {
            direito = filosofo + 1;
        }
        return direito;
    }

    public int aEsquerda(int filosofo) {
        int esquerdo;
        if (filosofo == PRIMEIRO_FILOSOFO) {
            esquerdo = ULTIMO_FILOSOFO;
        } else {
            esquerdo = filosofo - 1;
        }
        return esquerdo;
    }

    public int garfoEsquerdo(int filosofo) {
        return filosofo;
    }

    public int garfoDireito(int filosofo) {
        int garfoDireito;
        if (filosofo == ULTIMO_FILOSOFO) {
            garfoDireito = 0;
        } else {
            garfoDireito = filosofo + 1;
        }
        return garfoDireito;
    }

    public void imprimeEstadosFilosofos() {
        String texto = "*";
        System.out.print("Filósofos = [ ");
        for (int i = 0; i < NR_FILOSOFOS; i++) {
            switch (filosofos[i]) {
                case PENSANDO:
                    texto = "PENSANDO";
                    break;
                case FOME:
                    texto = "FOME    ";
                    break;
                case COMENDO:
                    texto = "COMENDO ";
                    break;
            }
            System.out.print(texto + " ");
        }
        System.out.println("]");
    }

    public void imprimeGarfos() {
        String garfo = "*";
        System.out.print("Garfos    = [ ");
        for (int i = 0; i < NR_FILOSOFOS; i++) {
            if (garfos[i]) {
                garfo = "LIVRE  ";
            } else {
                garfo = "OCUPADO";
            }
            System.out.print(garfo + " ");
        }
        System.out.println("]");
    }

    public void imprimeQuemEstaUsandoGarfos() {
        System.out.print("Usando    = [ ");
        for (int i = 0; i < NR_FILOSOFOS; i++) {
            if (!garfos[i]) {
                // Garfo ocupado - descobre quem está usando
                if (garfoEsquerdo(i) == i && filosofos[i] == COMENDO) {
                    System.out.print("Fil." + i + "  ");
                } else {
                    // Verifica se é o garfo direito de alguém
                    int filosofoAnterior = (i == 0) ? (NR_FILOSOFOS - 1) : (i - 1);
                    if (garfoDireito(filosofoAnterior) == i && filosofos[filosofoAnterior] == COMENDO) {
                        System.out.print("Fil." + filosofoAnterior + "  ");
                    } else {
                        System.out.print("---    ");
                    }
                }
            } else {
                System.out.print("---    ");
            }
        }
        System.out.println("]");
    }

    public void imprimirEstatisticasFinais() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         ESTATÍSTICAS FINAIS DO JANTAR DOS FILÓSOFOS        ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");

        int totalRefeicoes = 0;
        int totalEsperas = 0;

        System.out.println("║                                                            ║");
        System.out.println("║  DESEMPENHO INDIVIDUAL:                                    ║");
        System.out.println("║  ─────────────────────                                     ║");

        for (int i = 0; i < NR_FILOSOFOS; i++) {
            totalRefeicoes += contador[i];
            totalEsperas += tentativasTotal[i];
            System.out.printf("║  Filósofo %d: %3d refeições | %4d esperas                  ║%n",
                    i, contador[i], tentativasTotal[i]);
        }

        System.out.println("║                                                            ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║                    ESTATÍSTICAS GERAIS:                    ║");
        System.out.println("║------------------------------------------------------------║");
        System.out.printf(" ║  Total de operações:           %5d                         ║ %n", contadorOperacoes);
        System.out.printf(" ║  Total de refeições:           %5d                         ║%n", totalRefeicoes);
        System.out.printf(" ║  Total de esperas:             %5d                         ║%n", totalEsperas);
        System.out.printf(" ║  Média de refeições/filósofo:  %5.1f                       ║%n",
                totalRefeicoes / (double) NR_FILOSOFOS);
        System.out.printf("║  Média de esperas/filósofo:    %5.1f                       ║%n",
                totalEsperas / (double) NR_FILOSOFOS);

        System.out.println("║                                                            ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  ANÁLISE DE FAIRNESS (JUSTIÇA):                            ║");
        System.out.println("║  ──────────────────────────────                            ║");

        int max = contador[0], min = contador[0];
        int indexMax = 0, indexMin = 0;

        for (int i = 1; i < NR_FILOSOFOS; i++) {
            if (contador[i] > max) {
                max = contador[i];
                indexMax = i;
            }
            if (contador[i] < min) {
                min = contador[i];
                indexMin = i;
            }
        }

        System.out.printf("║  Filósofo que mais comeu:      Filósofo %d (%d vezes)    ║%n", indexMax, max);
        System.out.printf("║  Filósofo que menos comeu:     Filósofo %d (%d vezes)    ║%n", indexMin, min);
        System.out.printf("║  Diferença (max - min):        %d refeições               ║%n", max - min);

        if (max > 0) {
            double variacao = ((max - min) * 100.0 / max);
            System.out.printf("║  Variação percentual:          %.1f%%                     ║%n", variacao);
        }

        System.out.println("║                                                            ║");

        // Análise de starvation
        boolean houveStarvation = false;
        for (int i = 0; i < NR_FILOSOFOS; i++) {
            if (tentativasTotal[i] > contador[i] * 5) {
                houveStarvation = true;
                break;
            }
        }

        //Detecção de starvation

        if (houveStarvation) {
            System.out.println("║  ⚠️  ALERTA: Possível starvation detectado!               ║");
        } else {
            System.out.println("║  ✓  Sistema balanceado - sem starvation detectado         ║");
        }

        System.out.println("║                                                            ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  ESTADO FINAL:                                             ║");
        System.out.println("║  ────────────                                              ║");

        System.out.print("║  ");
        imprimeEstadosFilosofos();
        System.out.print("║  ");
        imprimeGarfos();

        System.out.println("║                                                            ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  ROTAÇÃO DOS GARFOS (Histórico de Uso):                   ║");
        System.out.println("║  ──────────────────────────────────                        ║");


        //Loop que itera que itera quais garfos os filosofos estão usando
        for (int i = 0; i < NR_FILOSOFOS; i++) {
            int garfoEsq = garfoEsquerdo(i);
            int garfoDir = garfoDireito(i);
            System.out.printf("║  Filósofo %d usa: Garfo %d (esquerdo) e Garfo %d (direito)  ║%n",
                    i, garfoEsq, garfoDir);
        }

        System.out.println("║                                                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }
}

