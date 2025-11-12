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
    int[] tentativasTotal = new int[5];
    int ultimoQueComeu = -1; // Evita repetição do mesmo filósofo

    public Mesa() {
        for (int i = 0; i < 5; i++) {
            garfos[i] = true;
            filosofos[i] = PENSANDO;
            tentativas[i] = 0;
            tentativasTotal[i] = 0;
            contador[i] = 0;
        }
    }

    public synchronized void pegarGarfos(int filosofo) {
        filosofos[filosofo] = FOME;

        // Evita repetição do mesmo filósofo se outro estiver com fome
        while (filosofos[aEsquerda(filosofo)] == COMENDO ||
                filosofos[aDireita(filosofo)] == COMENDO ||
                (ultimoQueComeu == filosofo && existeOutroComFome(filosofo))) {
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
        garfos[garfoEsquerdo(filosofo)] = false;
        garfos[garfoDireito(filosofo)] = false;
        filosofos[filosofo] = COMENDO;
        contador[filosofo]++;
        ultimoQueComeu = filosofo;

        // Impressão imediata de cada evento
        System.out.println("\n  Filósofo " + filosofo + " começou a comer.");
        System.out.println("    ↳ Pegou garfos [" + garfoEsquerdo(filosofo) + ", " + garfoDireito(filosofo) + "]");
        imprimeEstadosFilosofos();
        imprimeGarfos();
    }

    public synchronized void returningGarfos(int filosofo) {
        garfos[garfoEsquerdo(filosofo)] = true;
        garfos[garfoDireito(filosofo)] = true;
        filosofos[filosofo] = PENSANDO;

        System.out.println("  Filósofo " + filosofo + " terminou de comer e está pensando novamente.");
        System.out.println("    Liberou garfos [" + garfoEsquerdo(filosofo) + ", " + garfoDireito(filosofo) + "]");
        imprimeGarfos();

        notifyAll(); // Libera outros filósofos que estavam esperando
    }

    private boolean existeOutroComFome(int excetoFilosofo) {
        for (int i = 0; i < NR_FILOSOFOS; i++) {
            if (i != excetoFilosofo && filosofos[i] == FOME) {
                return true;
            }
        }
        return false;
    }

    public int aDireita(int filosofo) {
        return (filosofo == ULTIMO_FILOSOFO) ? PRIMEIRO_FILOSOFO : filosofo + 1;
    }

    public int aEsquerda(int filosofo) {
        return (filosofo == PRIMEIRO_FILOSOFO) ? ULTIMO_FILOSOFO : filosofo - 1;
    }

    public int garfoEsquerdo(int filosofo) {
        return filosofo;
    }

    public int garfoDireito(int filosofo) {
        return (filosofo == ULTIMO_FILOSOFO) ? 0 : filosofo + 1;
    }

    public void imprimeEstadosFilosofos() {
        System.out.print(" Estados dos filósofos = [ ");
        for (int i = 0; i < NR_FILOSOFOS; i++) {
            String texto;
            switch (filosofos[i]) {
                case PENSANDO: texto = "PENSANDO"; break;
                case FOME: texto = "FOME"; break;
                case COMENDO: texto = "COMENDO"; break;
                default: texto = "???"; break;
            }
            System.out.print(texto + " ");
        }
        System.out.println("]");
    }

    public void imprimeGarfos() {
        System.out.print("🍴  Garfos = [ ");
        for (int i = 0; i < NR_FILOSOFOS; i++) {
            System.out.print((garfos[i] ? "LIVRE" : "OCUPADO") + " ");
        }
        System.out.println("]");
    }

    public void imprimirEstatisticasFinais() {
        System.out.println("\n══════════════════════════════════════════════════════════════");
        System.out.println("  ESTATÍSTICAS FINAIS DO JANTAR DOS FILÓSOFOS");
        System.out.println("══════════════════════════════════════════════════════════════");

        int totalRefeicoes = 0, totalEsperas = 0;

        for (int i = 0; i < NR_FILOSOFOS; i++) {
            totalRefeicoes += contador[i];
            totalEsperas += tentativasTotal[i];
            System.out.printf("Filósofo %d → %3d refeições | %4d esperas%n", i, contador[i], tentativasTotal[i]);
        }

        System.out.println("──────────────────────────────────────────────────────────────");
        System.out.printf("Total de refeições: %d%n", totalRefeicoes);
        System.out.printf("Total de esperas:   %d%n", totalEsperas);
        System.out.println("──────────────────────────────────────────────────────────────");
    }
}
