package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class ServiceExecutionTimeAspect {

    private static final Logger logger = Logger.getLogger(ServiceExecutionTimeAspect.class.getName());

    @Around("execution(* tn.esprit.autoloc.service.*.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startNs = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            double durationMs = (System.nanoTime() - startNs) / 1_000_000.0;
            String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
            String methodName = joinPoint.getSignature().getName();
            logger.info(() -> String.format("Temps d'exécution de %s.%s() : %.2f ms", className, methodName, durationMs));
        }
    }
}
