Shopping - Architecture Microservices (LABO ACADEMY Sarl)

Ce projet est une architecture microservices avec Spring Boot et Spring Cloud. Il contient un service de decouverte Eureka, une API Gateway, un service produit (CRUD), un service commande qui appelle le service produit avec Feign, la documentation OpenAPI et la conteneurisation Docker.

Les services et leurs ports :
eureka-server : 8761
produit-service : 8081
commande-service : 8082
api-gateway : 8080


Lancement en local

On demarre les projets dans cet ordre : Eureka, puis Produit, puis Commande, puis Gateway.

cd eureka-server     && mvn spring-boot:run
cd produit-service   && mvn spring-boot:run
cd commande-service  && mvn spring-boot:run
cd api-gateway       && mvn spring-boot:run

Tableau de bord Eureka : http://localhost:8761
Documentation Swagger : http://localhost:8081/swagger-ui.html et http://localhost:8082/swagger-ui.html


Question 5 : Tests d'integration

Apres avoir demarre les 4 projets, on teste a travers la Gateway. Le prefixe /api est retire par StripPrefix=1.

1) Creation d'un produit

curl -X POST http://localhost:8080/api/products -H "Content-Type: application/json" -d "{\"nom\":\"Casque audio\",\"prix\":120.0,\"quantiteStock\":15}"

2) Creation d'une commande (verifie le stock, cree la commande, diminue le stock via Feign)

curl -X POST http://localhost:8080/api/commandes -H "Content-Type: application/json" -d "{\"productId\":5,\"quantite\":3}"

3) Verification que le stock a diminue (de 15 a 12)

curl http://localhost:8080/api/products/5


Question 8 : Lancer et verifier avec Docker

Construire les jar puis demarrer les conteneurs :

for s in eureka-server produit-service commande-service api-gateway; do (cd $s && mvn clean package -DskipTests); done
docker compose up --build -d

Verifier que les 4 conteneurs tournent :

docker compose ps

Tester un endpoint via la Gateway conteneurisee :

curl http://localhost:8080/api/products

Arreter et nettoyer (conteneurs, reseau et volumes) :

docker compose down -v


Questions theoriques

1) Role de Eureka et de la Gateway

Eureka est l'annuaire des services. Chaque microservice s'enregistre dessus au demarrage avec son nom et son adresse, et les autres services peuvent le retrouver sans connaitre son adresse IP. La Gateway est le point d'entree unique : le client appelle seulement la Gateway sur le port 8080, et elle redirige la requete vers le bon service en utilisant Eureka (lb://produit-service). Elle gere aussi l'equilibrage de charge.

2) Avantages et inconvenients des microservices par rapport a un monolithe

Avantages : on peut deployer plusieurs instances d'un seul service quand il est surcharge, chaque service se met a jour et se deploie de facon independante, chaque service peut utiliser sa propre base de donnees, et une panne reste isolee.

Inconvenients : plus de complexite (reseau, supervision, decouverte des services), les transactions reparties sur plusieurs bases sont difficiles, il y a de la latence reseau entre les services, et la coherence des donnees est plus compliquee. Le monolithe reste mieux pour une petite equipe ou une application simple.

3) Pourquoi StripPrefix=1 dans la Gateway

Le client appelle la Gateway avec le prefixe /api (exemple : /api/products/4), mais le service produit expose ses routes sous /products sans le /api. StripPrefix=1 enleve le premier morceau de l'URL (/api) avant d'envoyer la requete au service, donc /api/products/4 devient /products/4. Sans ce filtre, le service repondrait une erreur 404.

4) L'auto-configuration de Spring Boot

L'auto-configuration veut dire que Spring Boot configure automatiquement les beans selon les dependances presentes et les proprietes definies, sans tout configurer a la main. C'est le role de l'annotation @SpringBootApplication. Exemple dans le projet : dans le service produit, les dependances spring-boot-starter-data-jpa et h2 font que Spring Boot configure tout seul la connexion a la base et JPA a partir des proprietes spring.datasource et spring.jpa.

5) Comportement si le service produit tombe en panne

Eureka ne recoit plus ses signaux et retire le service du registre. La Gateway ne trouve plus le service pour /api/products et renvoie une erreur, mais les routes vers le service commande continuent de marcher, donc la panne reste isolee. Du cote Feign, l'appel du service commande vers le service produit echoue ; dans le projet l'erreur est attrapee et la commande est refusee avec un message clair au lieu de planter.


Gestion de version (Git / GitHub)

git init
git add .
git commit -m "Architecture microservices shopping - LABO ACADEMY"
git branch -M main
git remote add origin <URL_DU_DEPOT_GITHUB>
git push -u origin main
