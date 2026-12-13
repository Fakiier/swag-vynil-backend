package com.swagvynil.swag_vynil_backend.security;

import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklist {

    private final Map<String, Date> revocados = new ConcurrentHashMap<>();

    public void revocar(String jti, Date expiracion) {
        limpiarVencidos();
        revocados.put(jti, expiracion);
    }

    public boolean estaRevocado(String jti) {
        return jti != null && revocados.containsKey(jti);
    }

    private void limpiarVencidos() {
        Date ahora = new Date();
        revocados.values().removeIf(exp -> exp.before(ahora));
    }
}