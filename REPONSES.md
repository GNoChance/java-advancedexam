# REPONSES.md

Lien Git : _https://github.com/GNoChance/java-advancedexam_

---

## Section 1.A — Singleton & Double-Checked Locking

**1. Pourquoi le mot-clé `volatile` est-il indispensable sur l'instance dans le Double-Checked Locking ?**

Sans `volatile`, le compilateur et le processeur peuvent réordonner les instructions. Concrètement, l'écriture de la référence dans `instance` peut être visible par un autre thread *avant* que l'objet soit complètement initialisé en mémoire. Un deuxième thread pourrait alors passer la première vérification `if (instance == null)` avec une référence non-null mais un objet partiellement construit. `volatile` impose un ordre de lecture/écriture cohérent (barrière mémoire), garantissant que toute lecture de `instance` voit l'objet entièrement initialisé.

**2. Donne une alternative plus simple et tout aussi thread-safe en Java. Pourquoi est-elle préférable ?**

Le pattern **Initialization-on-demand holder** (ou simplement une initialisation statique directe) :

```java
public class GameServer {
    private static final GameServer INSTANCE = new GameServer();
    private GameServer() {}
    public static GameServer getInstance() { return INSTANCE; }
}
```

La JVM garantit que les champs statiques `final` sont initialisés une seule fois, de façon thread-safe, au chargement de la classe. C'est préférable car le code est plus lisible, moins sujet aux erreurs, et la JVM gère nativement la synchronisation sans overhead.

---

## Section 1.F — Pattern State

**3. Quelle est la différence entre le pattern State et un simple `if/else` sur un attribut `enum` ? Donne un avantage concret du State dans ce contexte.**

Avec un `enum` et des `if/else`, toute la logique de comportement du personnage est centralisée dans des méthodes qui grossissent à chaque ajout d'état. Le pattern State délègue le comportement à des objets distincts : chaque état encapsule sa propre logique et ses propres transitions.

Avantage concret : si l'on souhaite ajouter un état `Pétrifié` (le personnage ne peut ni attaquer ni recevoir de poison), il suffit de créer une classe `EtatPetrifie` sans toucher aux classes existantes — c'est le principe Open/Closed. Avec un `if/else` sur un `enum`, il faudrait modifier chaque méthode (`attaquer`, `recevoirPoison`, `mourir`) pour ajouter le nouveau cas, avec un risque de régression.

---

## Section 3.C — Réflexion & `setAccessible`

**4. Pourquoi faut-il appeler `field.setAccessible(true)` avant `field.get(objet)` pour les champs privés ?**

En Java, le contrôle d'accès est vérifié au moment de l'accès réflexif. Un champ déclaré `private` lève une `IllegalAccessException` si on tente de lire sa valeur via l'API Reflection sans avoir levé la restriction. `setAccessible(true)` contourne le gestionnaire d'accès (`AccessController`) et permet la lecture/écriture quel que soit le modificateur de visibilité.

**5. Cite un risque de sécurité lié à l'utilisation de `setAccessible()` en production.**

`setAccessible(true)` permet d'accéder à des champs `private` qui sont censés être encapsulés, comme des mots de passe, tokens, ou clés cryptographiques stockés dans des champs internes. Un attaquant ayant accès à la JVM (via une dépendance compromise ou une injection de bytecode) pourrait extraire ces données sensibles. De plus, cela peut contourner des invariants d'immutabilité (`final`) et corrompre l'état interne d'objets supposément immuables, ouvrant la voie à des failles d'intégrité ou d'élévation de privilèges.

---

## Section 4.C — Mini-framework REST par réflexion

**6. Le `RestEngine` lit les annotations `@Rest`, `@Get`, `@Post` via réflexion pour construire la table de routage. Explique en 3 lignes comment fonctionne ce mécanisme.**

Au démarrage, le `RestEngine` reçoit une liste de classes contrôleurs. Pour chaque classe, il lit l'annotation `@Rest` (via `clazz.getAnnotation(Rest.class)`) pour obtenir le chemin de base. Il itère ensuite sur les méthodes de la classe avec `clazz.getDeclaredMethods()`, détecte celles annotées `@Get` ou `@Post`, et construit une table de routage `(méthode HTTP + chemin complet) → Method`. À la réception d'une requête HTTP, le moteur cherche dans cette table et invoque la méthode Java correspondante via `method.invoke(instance, args)`, en résolvant les paramètres `@QueryParam` depuis la query string.