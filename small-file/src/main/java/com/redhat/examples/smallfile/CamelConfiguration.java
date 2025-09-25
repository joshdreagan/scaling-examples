package com.redhat.examples.smallfile;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.infinispan.remote.InfinispanRemoteConfiguration;
import org.apache.camel.component.infinispan.remote.InfinispanRemoteIdempotentRepository;
import org.infinispan.client.hotrod.RemoteCacheManager;

@ApplicationScoped
public class CamelConfiguration extends RouteBuilder {

  @Produces
  @Named("idempotentRepository")
  InfinispanRemoteIdempotentRepository idempotentRepository(RemoteCacheManager cacheManager) {
    InfinispanRemoteIdempotentRepository repo = new InfinispanRemoteIdempotentRepository("idempotentRepository");
    InfinispanRemoteConfiguration config = new InfinispanRemoteConfiguration();
    config.setCacheContainer(cacheManager);
    repo.setConfiguration(config);
    return repo;
  }

  @Override
  public void configure() throws Exception {
    // @formatter:off
    from("file:./target/data?move=.done&includeExt=tle&inProgressRepository=#idempotentRepository")
      .log("Processing file: [${header.CamelFileName}]")
    ;
    // @formatter:on
  }
}
