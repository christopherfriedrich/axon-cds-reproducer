package reproducer.axon.cds;

import org.axonframework.common.jdbc.PersistenceExceptionResolver;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AotConfiguration {

    /*
     * Provides a no-op PersistenceExceptionResolver to avoid issues with AOT cache generation,
     * as the default bean requires database access at initialization time.
     */
    @Bean
    @ConditionalOnProperty(value = "aot-run.enabled", havingValue = "true")
    PersistenceExceptionResolver persistenceExceptionResolver() {
        return exception -> false;
    }

}