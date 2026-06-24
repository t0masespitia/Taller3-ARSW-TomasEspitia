package edu.eci.arsw.eda;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.StreamEntryID;
import redis.clients.jedis.params.XAddParams;

import java.io.Closeable;
import java.util.List;
import java.util.Map;

public class RedisStreamPublisher implements Closeable {

    private final Jedis jedis;

    public RedisStreamPublisher(String host, int port) {
        this.jedis = new Jedis(host, port);
    }

    public StreamEntryID publish(String stream, Map<String, String> evento) {
        return jedis.xadd(stream, XAddParams.xAddParams(), evento);
    }

    public void crearGrupos(String stream) {
        List<String> grupos = List.of("fraude-group", "notif-group", "auditoria-group");
        for (String grupo : grupos) {
            try {
                jedis.xgroupCreate(stream, grupo, StreamEntryID.LAST_ENTRY, true);
            } catch (Exception e) {
                if (!e.getMessage().contains("BUSYGROUP")) {
                    throw e;
                }
            }
        }
    }

    @Override
    public void close() {
        jedis.close();
    }
}
