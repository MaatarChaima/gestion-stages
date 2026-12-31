# Client web de l'étudiant (CSR), servi par Nginx
FROM nginx:1.27-alpine
# adresse du back, modifiable au lancement (variable d'environnement BACK_URL)
ENV BACK_URL=http://back:8080
# Nginx remplace ${BACK_URL} dans ce modèle au démarrage du conteneur
COPY nginx.conf /etc/nginx/templates/default.conf.template
COPY public /usr/share/nginx/html
