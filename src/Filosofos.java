public class Filosofos extends Thread {

    final static int TEMPO_MAXIMO = 100;
    Mesa mesa;
    int filosofo;

    public Filosofos(String nome, Mesa mesadejantar, int fil) {
        super(nome);
        mesa = mesadejantar;
        filosofo = fil;
    }

    public void run() {
        int tempo = 0;
        try {
            while (!Thread.interrupted()) {
                // 1. PENSAR
                tempo = (int) (Math.random() * TEMPO_MAXIMO);
                pensar(tempo);

                // 2. PEGAR GARFOS
                mesa.pegarGarfos(filosofo);

                // 3. COMER
                tempo = (int) (Math.random() * TEMPO_MAXIMO);
                comer(tempo);

                // 4. DEVOLVER GARFOS
                mesa.returningGarfos(filosofo);
            }
        } catch (InterruptedException e) {
            // Thread foi interrompida - finaliza graciosamente
            System.out.println("Filósofo " + filosofo + " foi interrompido e está finalizando.");
        }
    }

    public void pensar(int tempo) throws InterruptedException {
        sleep(tempo);
    }

    public void comer(int tempo) throws InterruptedException {
        sleep(tempo);
    }


}
