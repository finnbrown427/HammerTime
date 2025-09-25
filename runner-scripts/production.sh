fuser -k 10500/tcp || true

source production/.env

java -jar production/libs/hammer-time-1.0.0.jar \
    --server.port=10500 \
    --server.servlet.contextPath=/prod \
    --spring.application.name=hammer-time \
    --spring.profiles.active=production
