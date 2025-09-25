package com.redhat.examples.stateful;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.infinispan.client.hotrod.RemoteCache;
import org.infinispan.client.hotrod.RemoteCacheManager;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Path("/ping")
public class PingResource {

  @Inject
  RemoteCacheManager cacheManager;

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  public Map<String, Object> ping(@HeaderParam("Authorization") String authorization) {
    Map<String, Object> body = new HashMap<>();

    // Determine local IP
    String ip = getLocalIp();
    body.put("ip", ip != null ? ip : "unknown");

    // Extract username from Authorization header (Basic auth)
    String username = extractUsernameFromAuth(authorization);
    body.put("username", username != null ? username : "anonymous");

    // Fetch and increment count from remote Infinispan cache using username as key
    Long current = incrementAndGetCounter((username != null && !username.isEmpty()) ? username : "anonymous");
    body.put("count", current == null ? 0 : current);

    return body;
  }

  private String getLocalIp() {
    String ip = null;
    try {
      ip = InetAddress.getLocalHost().getHostAddress();
    } catch (UnknownHostException e) {
      // Fallback in case IP cannot be resolved
      return null;
    }
    return ip;
  }

  private String extractUsernameFromAuth(String authorization) {
    if (authorization == null) {
      return null;
    }
    String auth = authorization.trim();
    if (auth.regionMatches(true, 0, "Basic ", 0, 6)) {
      String token = auth.substring(6).trim();
      try {
        String decoded = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
        int idx = decoded.indexOf(':');
        if (idx >= 0) {
          return decoded.substring(0, idx);
        } else {
          // If no colon is present, assume entire string is username
          return decoded;
        }
      } catch (IllegalArgumentException e) {
        // Invalid Base64 token
        return null;
      }
    }
    // Unsupported auth scheme; username not derivable
    return null;
  }

  private long incrementAndGetCounter(String key) {
    Long count = null;
    try {
      RemoteCache<String, Long> cache = cacheManager.getCache("counter");
      if (cache != null) {
        count = cache.get(key);
        count = (count == null) ? 1L : count + 1;
        cache.put(key, count);
      }
    } catch (Exception e) {
      // If cache is unavailable, leave count as null and do not fail the request
    }
    return count;
  }
}
