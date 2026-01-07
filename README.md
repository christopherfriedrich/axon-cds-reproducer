# Axon CDS archive / AOT cache issue

Minimal reproducer for [AxonFramework/AxonFramework#4052](https://github.com/AxonFramework/AxonFramework/issues/4052).

## Steps to reproduce

The `bootBuildImage` task is already correctly configured in the `build.gradle.kts`:

```kotlin
tasks.withType<BootBuildImage>().configureEach {
	environment.putAll(
		mapOf(
			"BP_JVM_CDS_ENABLED" to "true"
		)
	)
}
```

Furthermore, all necessary configuration is set in the [application.properties](./src/main/resources/application.properties) according to https://github.com/spring-projects/spring-lifecycle-smoke-tests/blob/main/README.adoc#training-run-configuration

To reproduce the issue, simply run 

```shell
./gradlew bootBuildImage
```

The CDS / JVM AOT cache training run should fail with:

```shell
    [creator]     org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'persistenceExceptionResolver' defined in class path resource [org/axonframework/springboot/autoconfig/JpaAutoConfiguration.class]: Failed to instantiate [org.axonframework.common.jdbc.PersistenceExceptionResolver]: Factory method 'persistenceExceptionResolver' threw exception with message: Connection to localhost:5432 refused. Check that the hostname and port are correct and that the postmaster is accepting TCP/IP connections.
    [creator]           at org.springframework.beans.factory.support.ConstructorResolver.instantiate(ConstructorResolver.java:657) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.ConstructorResolver.instantiateUsingFactoryMethod(ConstructorResolver.java:645) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.instantiateUsingFactoryMethod(AbstractAutowireCapableBeanFactory.java:1375) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBeanInstance(AbstractAutowireCapableBeanFactory.java:1205) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:569) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:529) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:339) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:373) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:337) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:202) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.DefaultListableBeanFactory.instantiateSingleton(DefaultListableBeanFactory.java:1228) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.DefaultListableBeanFactory.preInstantiateSingleton(DefaultListableBeanFactory.java:1194) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.DefaultListableBeanFactory.preInstantiateSingletons(DefaultListableBeanFactory.java:1130) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.context.support.AbstractApplicationContext.finishBeanFactoryInitialization(AbstractApplicationContext.java:990) ~[spring-context-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.context.support.AbstractApplicationContext.refresh(AbstractApplicationContext.java:627) ~[spring-context-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext.refresh(ServletWebServerApplicationContext.java:146) ~[spring-boot-3.5.9.jar:3.5.9]
    [creator]           at org.springframework.boot.SpringApplication.refresh(SpringApplication.java:752) ~[spring-boot-3.5.9.jar:3.5.9]
    [creator]           at org.springframework.boot.SpringApplication.refreshContext(SpringApplication.java:439) ~[spring-boot-3.5.9.jar:3.5.9]
    [creator]           at org.springframework.boot.SpringApplication.run(SpringApplication.java:318) ~[spring-boot-3.5.9.jar:3.5.9]
    [creator]           at org.springframework.boot.SpringApplication.run(SpringApplication.java:1361) ~[spring-boot-3.5.9.jar:3.5.9]
    [creator]           at org.springframework.boot.SpringApplication.run(SpringApplication.java:1350) ~[spring-boot-3.5.9.jar:3.5.9]
    [creator]           at reproducer.axon.cds.CdsApplication.main(CdsApplication.java:11) ~[runner.jar:0.0.1-SNAPSHOT]
    [creator]     Caused by: org.springframework.beans.BeanInstantiationException: Failed to instantiate [org.axonframework.common.jdbc.PersistenceExceptionResolver]: Factory method 'persistenceExceptionResolver' threw exception with message: Connection to localhost:5432 refused. Check that the hostname and port are correct and that the postmaster is accepting TCP/IP connections.
    [creator]           at org.springframework.beans.factory.support.SimpleInstantiationStrategy.lambda$instantiate$0(SimpleInstantiationStrategy.java:200) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.SimpleInstantiationStrategy.instantiateWithFactoryMethod(SimpleInstantiationStrategy.java:89) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.SimpleInstantiationStrategy.instantiate(SimpleInstantiationStrategy.java:169) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           at org.springframework.beans.factory.support.ConstructorResolver.instantiate(ConstructorResolver.java:653) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           ... 21 common frames omitted
    [creator]     Caused by: org.postgresql.util.PSQLException: Connection to localhost:5432 refused. Check that the hostname and port are correct and that the postmaster is accepting TCP/IP connections.
    [creator]           at org.postgresql.core.v3.ConnectionFactoryImpl.openConnectionImpl(ConnectionFactoryImpl.java:373) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           at org.postgresql.core.ConnectionFactory.openConnection(ConnectionFactory.java:57) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           at org.postgresql.jdbc.PgConnection.<init>(PgConnection.java:279) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           at org.postgresql.Driver.makeConnection(Driver.java:448) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           at org.postgresql.Driver.connect(Driver.java:298) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           at com.zaxxer.hikari.util.DriverDataSource.getConnection(DriverDataSource.java:127) ~[HikariCP-6.3.3.jar:na]
    [creator]           at com.zaxxer.hikari.pool.PoolBase.newConnection(PoolBase.java:370) ~[HikariCP-6.3.3.jar:na]
    [creator]           at com.zaxxer.hikari.pool.PoolBase.newPoolEntry(PoolBase.java:207) ~[HikariCP-6.3.3.jar:na]
    [creator]           at com.zaxxer.hikari.pool.HikariPool.createPoolEntry(HikariPool.java:488) ~[HikariCP-6.3.3.jar:na]
    [creator]           at com.zaxxer.hikari.pool.HikariPool.checkFailFast(HikariPool.java:576) ~[HikariCP-6.3.3.jar:na]
    [creator]           at com.zaxxer.hikari.pool.HikariPool.<init>(HikariPool.java:97) ~[HikariCP-6.3.3.jar:na]
    [creator]           at com.zaxxer.hikari.HikariDataSource.getConnection(HikariDataSource.java:111) ~[HikariCP-6.3.3.jar:na]
    [creator]           at org.axonframework.eventsourcing.eventstore.jpa.SQLErrorCodesResolver.getDatabaseProductNameFromDataSource(SQLErrorCodesResolver.java:181) ~[axon-eventsourcing-4.12.2.jar:4.12.2]
    [creator]           at org.axonframework.eventsourcing.eventstore.jpa.SQLErrorCodesResolver.<init>(SQLErrorCodesResolver.java:93) ~[axon-eventsourcing-4.12.2.jar:4.12.2]
    [creator]           at org.axonframework.springboot.autoconfig.JpaAutoConfiguration.persistenceExceptionResolver(JpaAutoConfiguration.java:101) ~[axon-spring-boot-autoconfigure-4.12.2.jar:4.12.2]
    [creator]           at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(Unknown Source) ~[na:na]
    [creator]           at java.base/java.lang.reflect.Method.invoke(Unknown Source) ~[na:na]
    [creator]           at org.springframework.beans.factory.support.SimpleInstantiationStrategy.lambda$instantiate$0(SimpleInstantiationStrategy.java:172) ~[spring-beans-6.2.15.jar:6.2.15]
    [creator]           ... 24 common frames omitted
    [creator]     Caused by: java.net.ConnectException: Connection refused
    [creator]           at java.base/sun.nio.ch.Net.pollConnect(Native Method) ~[na:na]
    [creator]           at java.base/sun.nio.ch.Net.pollConnectNow(Unknown Source) ~[na:na]
    [creator]           at java.base/sun.nio.ch.NioSocketImpl.timedFinishConnect(Unknown Source) ~[na:na]
    [creator]           at java.base/sun.nio.ch.NioSocketImpl.connect(Unknown Source) ~[na:na]
    [creator]           at java.base/java.net.SocksSocketImpl.connect(Unknown Source) ~[na:na]
    [creator]           at java.base/java.net.Socket.connect(Unknown Source) ~[na:na]
    [creator]           at org.postgresql.core.PGStream.createSocket(PGStream.java:261) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           at org.postgresql.core.PGStream.<init>(PGStream.java:122) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           at org.postgresql.core.v3.ConnectionFactoryImpl.tryConnect(ConnectionFactoryImpl.java:146) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           at org.postgresql.core.v3.ConnectionFactoryImpl.openConnectionImpl(ConnectionFactoryImpl.java:289) ~[postgresql-42.7.8.jar:42.7.8]
    [creator]           ... 41 common frames omitted
```

## Workaround

Create a custom PersistenceExceptionResolver bean, which does not open connections to the DB eagerly, see also [AotConfiguration.java](./src/main/java/reproducer/axon/cds/AotConfiguration.java).

```java
@Configuration
static class AotCacheConfiguration {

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
```

Then, set the following environment variable for the `BootBuildImage` task in [build.gradle.kts](./build.gradle.kts):

```
tasks.withType<BootBuildImage>().configureEach {
	environment.putAll(mapOf(
          "BP_JVM_CDS_ENABLED" to "true",
          "TRAINING_RUN_JAVA_TOOL_OPTIONS" to "-Daot-run.enabled=true"
	))
}
```

## Related Documentation

- https://docs.spring.io/spring-boot/how-to/aot-cache.html#howto.aot-cache.training-run-configuration
- https://github.com/spring-projects/spring-lifecycle-smoke-tests/blob/main/README.adoc#training-run-configuration
- https://github.com/paketo-buildpacks/spring-boot?tab=readme-ov-file#configuration
  - Enable CDS with BP_JVM_CDS_ENABLED=true, for Java < 24
  - For Java > 24, enable AOT cache with BP_JVM_AOTCACHE_ENABLED=true