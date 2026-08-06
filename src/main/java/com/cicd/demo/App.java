package com.cicd.demo;

import static spark.Spark.*;

public class App {
  public static void main(String[] args) {
    port(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
    get("/health", (req, res) -> {
      res.type("application/json");
      return "{\"status\":\"ok\",\"service\":\"cicd-demo-java\"}";
    });
    get("/", (req, res) -> "cicd-demo-java");
  }
}
