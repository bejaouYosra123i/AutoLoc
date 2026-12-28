package tn.esprit.autoloc.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class RepositoryLogging {

    private static final Logger logger = Logger.getLogger(RepositoryLogging.class.getName());

    @Pointcut("execution(public * tn.esprit.autoloc.repository.*.*(..))")
    public void repositoryPublicMethods() {
        // Pointcut pour les méthodes publiques de la couche repository
    }

    @Before("repositoryPublicMethods()")
    public void logBefore(JoinPoint joinPoint) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        logger.info(() -> String.format("Début d'exécution : %s.%s()", className, methodName));
    }

    @After("repositoryPublicMethods()")
    public void logAfter(JoinPoint joinPoint) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        logger.info(() -> String.format("Fin d'exécution : %s.%s()", className, methodName));
    }
}
