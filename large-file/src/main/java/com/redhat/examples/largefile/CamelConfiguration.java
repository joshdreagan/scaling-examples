package com.redhat.examples.largefile;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.infinispan.remote.InfinispanRemoteConfiguration;
import org.apache.camel.component.infinispan.remote.InfinispanRemoteIdempotentRepository;
import org.apache.camel.dataformat.zipfile.ZipSplitter;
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
    from("file:./target/data?move=.done&includeExt=zip")
      .log("Processing file: [${header.CamelFileName}]")
      .split(new ZipSplitter()).streaming()
        .idempotentConsumer(simple("${header.CamelFileName}:${header.zipFileName}")).idempotentRepository("idempotentRepository")
          .log("Processing entry: [${header.zipFileName}]")
        .end()
      .end()
    ;
    // @formatter:on
  }
}
