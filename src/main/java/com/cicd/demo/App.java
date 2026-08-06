package com.cicd.demo;

import static spark.Spark.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public class App {
  private static final Path CONFIG_DIR = Paths.get(
      System.getenv().getOrDefault("NACOS_CONFIG_DIR", "/app/config"));

  public static void main(String[] args) {
    port(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
    get("/health", (req, res) -> {
      res.type("application/json");
      return "{\"status\":\"ok\",\"service\":\"cicd-demo-java\"}";
    });
    get("/", (req, res) -> "cicd-demo-java");
    get("/config", (req, res) -> {
      res.type("application/json");
      return toJson(loadConfigView());
    });
  }

  static Map<String, Object> loadConfigView() {
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("config_dir", CONFIG_DIR.toString());
    out.put("config_dir_exists", Files.isDirectory(CONFIG_DIR));
    out.put("nacos_server_addr", System.getenv().getOrDefault("NACOS_SERVER_ADDR", ""));
    out.put("nacos_namespace", System.getenv().getOrDefault("NACOS_NAMESPACE", ""));
    out.put("nacos_group", System.getenv().getOrDefault("NACOS_GROUP", ""));
    out.put("greeting", System.getenv().getOrDefault("DEMO_GREETING", "default-greeting"));

    Map<String, String> files = new LinkedHashMap<>();
    Properties props = new Properties();
    if (Files.isDirectory(CONFIG_DIR)) {
      try (DirectoryStream<Path> stream = Files.newDirectoryStream(CONFIG_DIR)) {
        for (Path p : stream) {
          if (!Files.isRegularFile(p)) {
            continue;
          }
          String content = Files.readString(p, StandardCharsets.UTF_8);
          files.put(p.getFileName().toString(), content);
          if (p.getFileName().toString().endsWith(".properties")) {
            props.load(Files.newBufferedReader(p, StandardCharsets.UTF_8));
          }
        }
      } catch (IOException e) {
        out.put("read_error", e.getMessage());
      }
    }
    out.put("files", files);
    if (props.getProperty("demo.greeting") != null) {
      out.put("greeting", props.getProperty("demo.greeting"));
    }
    out.put("demo_source", props.getProperty("demo.source", ""));
    out.put("nacos_effective", !files.isEmpty() || !String.valueOf(out.get("nacos_server_addr")).isEmpty());
    return out;
  }

  private static String toJson(Map<String, Object> map) {
    StringBuilder sb = new StringBuilder("{");
    boolean first = true;
    for (Map.Entry<String, Object> e : map.entrySet()) {
      if (!first) {
        sb.append(',');
      }
      first = false;
      sb.append('"').append(escape(e.getKey())).append('"').append(':');
      Object v = e.getValue();
      if (v instanceof Map<?, ?> nested) {
        sb.append('{');
        boolean nf = true;
        for (Map.Entry<?, ?> ne : nested.entrySet()) {
          if (!nf) {
            sb.append(',');
          }
          nf = false;
          sb.append('"').append(escape(String.valueOf(ne.getKey()))).append('"').append(':')
              .append('"').append(escape(String.valueOf(ne.getValue()))).append('"');
        }
        sb.append('}');
      } else if (v instanceof Boolean || v instanceof Number) {
        sb.append(v);
      } else {
        sb.append('"').append(escape(String.valueOf(v))).append('"');
      }
    }
    sb.append('}');
    return sb.toString();
  }

  private static String escape(String s) {
    return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
  }
}
