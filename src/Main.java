
public class Main {
    public static void main(String[] args) {

        Mesa mesa = new Mesa();

        Thread[] threads = new Thread[5];
        System.out.println("========================================");
        System.out.println("  JANTAR DOS FILÓSOFOS - INICIANDO");
        System.out.println("========================================\n");

        // Imprime estado inicial
        System.out.println("ESTADO INICIAL:");
        mesa.imprimeEstadosFilosofos();
        mesa.imprimeGarfos();
        System.out.println();

        // Cria e inicia as 5 threads
        for (int filosofo = 0; filosofo < 5; filosofo++) {
            threads[filosofo] = new Filosofos("Filosofo_" + filosofo, mesa, filosofo);
            threads[filosofo].start();
        }

        // Define tempo de execução (10 segundos)
        int tempoExecucao = 10000; // 10 segundos

        try {
            System.out.println("Simulação rodando por " + (tempoExecucao/1000) + " segundos...\n");

            // Aguarda o tempo definido
            Thread.sleep(tempoExecucao);

            System.out.println("\n========================================");
            System.out.println("  TEMPO ESGOTADO - ENCERRANDO");
            System.out.println("========================================\n");

            // Interrompe todas as threads
            for (Thread t : threads) {
                t.interrupt();
            }

            // Aguarda todas as threads terminarem
            for (Thread t : threads) {
                t.join(1000);
            }

            // Imprime estatísticas finais
            mesa.imprimirEstatisticasFinais();

        } catch (InterruptedException e) {
            System.err.println("Simulação interrompida!");
        }

        System.out.println("\n========================================");
        System.out.println("  PROGRAMA FINALIZADO");
        System.out.println("========================================");
        System.exit(0);




        }
    }
