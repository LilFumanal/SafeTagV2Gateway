# 🚪 Gateway Service (SafeTag)

## 📖 Rôle
Le `gateway-service` est le point d'entrée unique de l'architecture SafeTag. 
Il a deux responsabilités majeures :
1. **Routage** : Rediriger les requêtes entrantes vers le microservice approprié.
2. **Sécurité (Filtre JWT)** : Intercepter et valider les tokens JWT avant d'autoriser l'accès aux routes protégées. 

*Note : Les microservices en aval (user, review, etc.) font confiance à la Gateway et n'ont pas besoin de revalider le token.*

## ⚙️ Configuration (Variables d'environnement)
Pour fonctionner, la Gateway nécessite une configuration commune avec le `user-service` concernant la clé JWT :

```properties
# Application
server.port=8080

# Profil: la configuration par défaut est prod; utiliser local explicitement pour le développement
SPRING_PROFILES_ACTIVE=local

# JWT secret Base64 (même valeur que user-service; nécessaire dans les deux profils)
JWT_SECRET=<secret-base64>
```
En production, définir `SPRING_PROFILES_ACTIVE=prod` et fournir un `JWT_SECRET` fort, partagé avec `user-service`. Sans ces variables, l'application échoue au démarrage plutôt que d'utiliser la clé de développement.

## 🛣️ Routage des Services (via `GatewayConfig.java`)

La Gateway intercepte les requêtes publiques et les redirige vers les microservices correspondants. 
Les routes internes (`/api/internal/**`) ne sont **pas exposées**, garantissant la sécurité des communications inter-services.

| Service concerné | Préfixe d'URL (Public) |
| :--- | :--- |
| **User Service** | `/api/v1/users/**` |
| **Review Service** | `/api/v1/reviews/**` |
| **RPPS Service** | `/api/v1/rpps/**` |
| **Moderation Service** | `/api/v1/moderation/**` |


## 🚀 Lancement
Le service se lance comme une application Spring Boot classique :
```./mvnw spring-boot:run```
