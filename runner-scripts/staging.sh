fuser -k 9500/tcp || true

source staging/.env

java -jar staging/libs/hammer-time-1.0.0.jar \
    --server.port=9500 \
    --server.servlet.contextPath=/test \
    --spring.application.name=hammer-time \
    --spring.profiles.active=staging
