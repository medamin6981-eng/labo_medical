/**
 * CONFIGURATION DE L'API
 *
 * - url : adresse de l'API Spring Boot (backend/). Tous les chemins des
 *   services sont ajoutés à la suite, ex. url + "/patients".
 *
 * - utiliserDonneesFictives :
 *     true  → le front fonctionne SEUL avec les données de core/mock/mock-db.ts
 *             (pratique tant que le back-end n'est pas prêt) ;
 *     false → le front appelle le vrai back-end à l'adresse ci-dessus.
 *
 *   ➜ Quand l'API sera prête, il suffit de passer ce booléen à false.
 */
export const API_CONFIG = {
  url: 'http://localhost:8080/api',
  utiliserDonneesFictives: true,
};
