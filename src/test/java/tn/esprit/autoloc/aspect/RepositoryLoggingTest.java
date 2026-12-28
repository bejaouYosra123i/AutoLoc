package tn.esprit.autoloc.aspect;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RepositoryLoggingTest {

    @Test
    void logBeforeAndAfter_ShouldLogMethodAndClassNameForRepositoryPublicMethod() {
        IAgenceRepository target = mock(IAgenceRepository.class);
        when(target.findByNom("Tunis")).thenReturn(List.of(new Agence()));

        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new RepositoryLogging());
        IAgenceRepository proxy = factory.getProxy();

        Logger logger = Logger.getLogger(RepositoryLogging.class.getName());
        List<String> loggedMessages = new ArrayList<>();
        Handler testHandler = new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                loggedMessages.add(logRecord.getMessage());
            }

            @Override
            public void flush() {
                // Aucun buffer utilisé dans ce handler de test
            }

            @Override
            public void close() {
                // Aucune ressource à libérer
            }
        };

        logger.addHandler(testHandler);
        try {
            List<Agence> result = proxy.findByNom("Tunis");
            assertEquals(1, result.size());
        } finally {
            logger.removeHandler(testHandler);
        }

        assertEquals(2, loggedMessages.size());
        assertTrue(loggedMessages.get(0).contains("Début d'exécution"));
        assertTrue(loggedMessages.get(0).contains("IAgenceRepository"));
        assertTrue(loggedMessages.get(0).contains("findByNom"));

        assertTrue(loggedMessages.get(1).contains("Fin d'exécution"));
        assertTrue(loggedMessages.get(1).contains("IAgenceRepository"));
        assertTrue(loggedMessages.get(1).contains("findByNom"));
    }
}
