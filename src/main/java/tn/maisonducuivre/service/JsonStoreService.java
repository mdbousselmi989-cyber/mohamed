package tn.maisonducuivre.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JsonStoreService {
  private final ObjectMapper mapper = new ObjectMapper();
  private final Path dataDir = Paths.get("data");
  private final Map<String,Object> lockMap = new ConcurrentHashMap<>();

  @PostConstruct public void init() throws IOException { Files.createDirectories(dataDir); }
  private Object lock(String name){ return lockMap.computeIfAbsent(name,k->new Object()); }
  private Path path(String name){ return dataDir.resolve(name+".json"); }

  public Map<String,Object> readMap(String name, Map<String,Object> defaults){
    synchronized(lock(name)){
      Path p=path(name); if(!Files.exists(p)){ write(name,defaults); return new LinkedHashMap<>(defaults); }
      try { return mapper.readValue(p.toFile(), new TypeReference<>(){}); }
      catch(Exception e){ return new LinkedHashMap<>(defaults); }
    }
  }
  public List<Map<String,Object>> readList(String name, List<Map<String,Object>> defaults){
    synchronized(lock(name)){
      Path p=path(name); if(!Files.exists(p)){ write(name,defaults); return new ArrayList<>(defaults); }
      try { return mapper.readValue(p.toFile(), new TypeReference<>(){}); }
      catch(Exception e){ return new ArrayList<>(defaults); }
    }
  }
  public void write(String name,Object value){
    synchronized(lock(name)){
      try { mapper.writerWithDefaultPrettyPrinter().writeValue(path(name).toFile(),value); }
      catch(IOException e){ throw new IllegalStateException("Impossible d'enregistrer les données",e); }
    }
  }
}
