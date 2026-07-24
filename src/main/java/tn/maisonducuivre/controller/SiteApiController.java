package tn.maisonducuivre.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.maisonducuivre.service.JsonStoreService;

import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class SiteApiController {
  private final JsonStoreService store;
  private static final String ADMIN_EMAIL="admin@maisonducuivre.tn";
  private static final String ADMIN_PASSWORD="Cuivre2026!";
  public SiteApiController(JsonStoreService store){this.store=store;}

  private Map<String,Object> defaults(){
    Map<String,Object> c=new LinkedHashMap<>();
    c.put("siteName","Maison du Cuivre"); c.put("logoText","MC"); c.put("logoImage","");
    c.put("phone","+216 00 000 000"); c.put("email","contact@maisonducuivre.tn"); c.put("address","Tunis, Tunisie");
    c.put("facebook","#"); c.put("instagram","#"); c.put("tiktok","#"); c.put("whatsapp","#");
    c.put("heroTitle","L’art du cuivre fait main"); c.put("heroText","Des créations artisanales uniques pour illuminer et sublimer vos espaces.");
    c.put("heroButton1","Voir les produits"); c.put("heroButton2","Nous contacter"); c.put("heroImage","assets/images/hero.svg");
    c.put("aboutTitle","Un savoir-faire transmis avec passion"); c.put("aboutText","Depuis plus de 20 ans, Maison du Cuivre transforme le métal en pièces décoratives élégantes, durables et personnalisables.");
    c.put("aboutImage","assets/images/about.svg"); c.put("homeSectionTitle","Des pièces uniques pour chaque espace");
    c.put("homeSectionText","Découvrez des collections conçues pour les particuliers, les hôtels, les restaurants, les spas et les espaces professionnels.");
    c.put("servicesTitle","Nos services"); c.put("servicesIntro","Conception, fabrication et accompagnement pour tous vos projets en cuivre.");
    c.put("productsTitle","Nos produits"); c.put("productsIntro","Découvrez nos cinq collections principales.");
    c.put("contactTitle","Contact"); c.put("contactIntro","Parlez-nous de votre projet et recevez une réponse personnalisée.");
    c.put("footerText","Créations artisanales en cuivre pour particuliers et professionnels."); c.put("updatedDate",java.time.LocalDate.now().toString());
    return c;
  }
  private List<Map<String,Object>> blocks(String type){
    if(type.equals("home")) return List.of(
      new LinkedHashMap<>(Map.of("title","Lustres","text","Des créations majestueuses pour donner du caractère à vos espaces.","image","assets/images/lustres.svg","link","lustres.html","button","Voir la collection")),
      new LinkedHashMap<>(Map.of("title","Miroirs","text","Des cadres en cuivre martelé qui transforment la lumière.","image","assets/images/miroirs.svg","link","miroirs.html","button","Voir la collection")),
      new LinkedHashMap<>(Map.of("title","Tables","text","Des tables artisanales pensées comme de véritables œuvres.","image","assets/images/tables.svg","link","tables.html","button","Voir la collection")));
    if(type.equals("service")) return List.of(
      new LinkedHashMap<>(Map.of("title","Création sur mesure","text","Dimensions, motifs, matières et finitions adaptés à votre projet.","image","assets/images/service1.svg","link","","button","")),
      new LinkedHashMap<>(Map.of("title","Décoration professionnelle","text","Solutions pour hôtels, restaurants, spas, boutiques et bureaux.","image","assets/images/service2.svg","link","","button","")),
      new LinkedHashMap<>(Map.of("title","Conseil et installation","text","Accompagnement depuis l’idée jusqu’à l’installation finale.","image","assets/images/service3.svg","link","","button","")));
    return List.of(
      new LinkedHashMap<>(Map.of("title","Lustres","text","Des luminaires qui donnent du caractère à vos intérieurs.","image","assets/images/lustres.svg","link","lustres.html","button","Découvrir")),
      new LinkedHashMap<>(Map.of("title","Miroirs","text","Des miroirs élégants encadrés de cuivre travaillé.","image","assets/images/miroirs.svg","link","miroirs.html","button","Découvrir")),
      new LinkedHashMap<>(Map.of("title","Tables","text","Des tables décoratives personnalisables.","image","assets/images/tables.svg","link","tables.html","button","Découvrir")),
      new LinkedHashMap<>(Map.of("title","Appliques","text","Une lumière chaleureuse pour les murs.","image","assets/images/appliques.svg","link","appliques.html","button","Découvrir")),
      new LinkedHashMap<>(Map.of("title","Lampes à poser","text","Des pièces raffinées pour chaque ambiance.","image","assets/images/lampes.svg","link","lampes.html","button","Découvrir")));
  }
  private void auth(String token){ if(!"java-admin-token".equals(token)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED); }

  @GetMapping("/content") public Map<String,Object> content(){return store.readMap("content",defaults());}
  @GetMapping("/blocks/{type}") public List<Map<String,Object>> getBlocks(@PathVariable String type){return store.readList("blocks-"+type,blocks(type));}
  @GetMapping("/products/{category}") public List<Map<String,Object>> products(@PathVariable String category){return store.readList("products-"+category,List.of());}

  @PostMapping("/admin/login") public Map<String,String> login(@RequestBody Map<String,String> body){
    if(ADMIN_EMAIL.equals(body.get("email"))&&ADMIN_PASSWORD.equals(body.get("password"))) return Map.of("token","java-admin-token");
    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Identifiants incorrects");
  }
  @PutMapping("/admin/content") public Map<String,Object> saveContent(@RequestHeader("X-Admin-Token") String t,@RequestBody Map<String,Object> body){auth(t);store.write("content",body);return body;}
  @PutMapping("/admin/blocks/{type}") public List<Map<String,Object>> saveBlocks(@RequestHeader("X-Admin-Token") String t,@PathVariable String type,@RequestBody List<Map<String,Object>> body){auth(t);store.write("blocks-"+type,body);return body;}
  @PutMapping("/admin/products/{category}") public List<Map<String,Object>> saveProducts(@RequestHeader("X-Admin-Token") String t,@PathVariable String category,@RequestBody List<Map<String,Object>> body){auth(t);store.write("products-"+category,body);return body;}

  @PostMapping("/requests") public Map<String,Object> addRequest(@RequestBody Map<String,Object> body){
    List<Map<String,Object>> rows=store.readList("requests",List.of()); Map<String,Object> item=new LinkedHashMap<>(body);
    item.put("id",UUID.randomUUID().toString()); item.put("createdAt",OffsetDateTime.now().toString()); item.put("status","Nouvelle"); rows.add(0,item); store.write("requests",rows); return item;
  }
  @GetMapping("/admin/requests") public List<Map<String,Object>> requests(@RequestHeader("X-Admin-Token") String t){auth(t);return store.readList("requests",List.of());}
  @PutMapping("/admin/requests") public List<Map<String,Object>> saveRequests(@RequestHeader("X-Admin-Token") String t,@RequestBody List<Map<String,Object>> rows){auth(t);store.write("requests",rows);return rows;}
}
