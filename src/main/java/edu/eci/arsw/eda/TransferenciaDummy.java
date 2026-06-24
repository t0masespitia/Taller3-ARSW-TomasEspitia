package edu.eci.arsw.eda;

import redis.clients.jedis.StreamEntryID;

import java.util.List;
import java.util.Random;

public class TransferenciaDummy {

    private static final String STREAM = "banco.transferencias";
    private static final List<String> CUENTAS = List.of(
            "cta-101", "cta-202", "cta-303", "cta-404", "cta-505"
    );
    private static final List<String> MONTOS = List.of(
            "50000", "150000", "200000", "320000"
    );

    public static void main(String[] args) throws InterruptedException {
        int cantidad = args.length > 0 ? Integer.parseInt(args[0]) : 5;
        long delayMs = args.length > 1 ? Long.parseLong(args[1]) : 1000L;

        Random random = new Random();

        try (RedisStreamPublisher publisher = new RedisStreamPublisher("localhost", 6379)) {
            publisher.crearGrupos(STREAM);

            for (int i = 1; i <= cantidad; i++) {
                String from = CUENTAS.get(random.nextInt(CUENTAS.size()));
                String to;
                do {
                    to = CUENTAS.get(random.nextInt(CUENTAS.size()));
                } while (to.equals(from));

                String amount = MONTOS.get(random.nextInt(MONTOS.size()));

                TransferenciaEvent evento = TransferenciaEvent.create(i, from, to, amount);
                StreamEntryID id = publisher.publish(STREAM, evento.toMap());

                System.out.printf("[%d/%d] ID=%s | transferId=%s | from=%s | to=%s | amount=%s COP%n",
                        i, cantidad, id, evento.transferId(), evento.from(), evento.to(), evento.amount());

                if (i < cantidad) {
                    Thread.sleep(delayMs);
                }
            }

            System.out.println("\n--- Comandos para verificar en redis-cli ---");
            System.out.printf("XRANGE %s - +%n", STREAM);
            System.out.printf("XPENDING %s fraude-group - + 10%n", STREAM);
            System.out.printf("XPENDING %s notif-group - + 10%n", STREAM);
            System.out.printf("XPENDING %s auditoria-group - + 10%n", STREAM);
        }
    }
}
