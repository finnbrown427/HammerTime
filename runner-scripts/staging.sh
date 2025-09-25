fuser -k 9500/tcp || true

source staging/.env

java -jar staging/libs/hammer-time-0.0.1-SNAPSHOT.jar \
    --server.port=9500 \
    --server.servlet.contextPath=/test \
    --spring.application.name=hammer-time \
    --spring.profiles.active=staging
