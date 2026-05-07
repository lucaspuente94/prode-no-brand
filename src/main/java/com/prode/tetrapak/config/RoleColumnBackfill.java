package com.prode.tetrapak.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Tras añadir la columna {@code role} a {@code usuarios} con filas existentes, puede quedar
 * en null. Normaliza a 'USER' en base de datos para alinear con la lógica de la entidad.
 */
@Component
@Order(1)
public class RoleColumnBackfill implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(RoleColumnBackfill.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) {
        try {
            int n = entityManager
                    .createNativeQuery("UPDATE usuarios SET role = 'USER' WHERE role IS NULL")
                    .executeUpdate();
            if (n > 0) {
                log.info("Backfill de role: {} usuario(s) actualizados a USER.", n);
            }
        } catch (Exception e) {
            log.warn("No se pudo ejecutar backfill de role (¿columna inexistente en esta BD?): {}",
                    e.getMessage());
        }
    }
}
