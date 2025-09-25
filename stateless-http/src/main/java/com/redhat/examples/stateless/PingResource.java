package com.redhat.examples.stateless;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

@Path("/ping")
public class PingResource {

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  public Map<String, Object> ping() {
    Map<String, Object> body = new HashMap<>();
    try {
      String ip = InetAddress.getLocalHost().getHostAddress();
      body.put("ip", ip);
    } catch (UnknownHostException e) {
      // Fallback in case IP cannot be resolved
      body.put("ip", "unknown");
    }
    return body;
  }
}
