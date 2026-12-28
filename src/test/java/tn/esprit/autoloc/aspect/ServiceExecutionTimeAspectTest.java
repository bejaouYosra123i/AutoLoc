package tn.esprit.autoloc.aspect;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ServiceExecutionTimeAspectTest {

    @Test
    void measureExecutionTime_ShouldLogDurationAndReturnResult() {
        IAgenceService target = mock(IAgenceService.class);
        Agence expected = new Agence();
        expected.setNom("Agence Tunis");
        when(target.findByNom("Agence Tunis")).thenReturn(expected);

        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new ServiceExecutionTimeAspect());
        IAgenceService proxy = factory.getProxy();

        Logger logger = Logger.getLogger(ServiceExecutionTimeAspect.class.getName());
        List<String> loggedMessages = new ArrayList<>();
        Handler testHandler = createCollectingHandler(loggedMessages);

        logger.addHandler(testHandler);
        try {
            Agence actual = proxy.findByNom("Agence Tunis");
            assertSame(expected, actual);
        } finally {
            logger.removeHandler(testHandler);
        }

        assertEquals(1, loggedMessages.size());
        String log = loggedMessages.get(0);
        assertTrue(log.contains("Temps d'exécution"));
        assertTrue(log.contains("IAgenceService"));
        assertTrue(log.contains("findByNom"));
        assertTrue(log.contains("ms"));
    }

    @Test
    void measureExecutionTime_WhenMethodThrows_ShouldStillLogDurationAndPropagateException() {
        IAgenceService target = mock(IAgenceService.class);
        when(target.findByNom("Inconnue")).thenThrow(new IllegalStateException("Introuvable"));

        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new ServiceExecutionTimeAspect());
        IAgenceService proxy = factory.getProxy();

        Logger logger = Logger.getLogger(ServiceExecutionTimeAspect.class.getName());
        List<String> loggedMessages = new ArrayList<>();
        Handler testHandler = createCollectingHandler(loggedMessages);

        logger.addHandler(testHandler);
        try {
            assertThrows(IllegalStateException.class, () -> proxy.findByNom("Inconnue"));
        } finally {
            logger.removeHandler(testHandler);
        }

        assertEquals(1, loggedMessages.size());
        assertTrue(loggedMessages.get(0).contains("findByNom"));
        assertTrue(loggedMessages.get(0).contains("ms"));
    }

    private Handler createCollectingHandler(List<String> loggedMessages) {
        return new Handler() {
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
    }
}
