# The platform layer: the platform plugins and what only they need, under /platform.
FROM eclipse-temurin:25-jdk AS build

ARG GITHUB_USER

WORKDIR /workspace

COPY gradle/ gradle/
COPY gradlew gradle.properties settings.gradle.kts build.gradle.kts ./
COPY grounds-minestom-platform/build.gradle.kts grounds-minestom-platform/
COPY layer/build.gradle.kts layer/

RUN --mount=type=cache,target=/root/.gradle/caches,sharing=locked \
    --mount=type=cache,target=/root/.gradle/wrapper,sharing=locked \
    --mount=type=secret,id=github_token,required=true \
    --mount=type=secret,id=gradle_init,target=/root/.gradle/init.d/grounds-maven-mirror.init.gradle.kts,required=false \
    /bin/sh -euc '\
      : "${GITHUB_USER:?GITHUB_USER build arg is required}"; \
      token="$(cat /run/secrets/github_token)"; \
      ./gradlew --no-daemon --stacktrace \
        -Pgithub.user="${GITHUB_USER}" \
        -Pgithub.token="${token}" \
        :layer:platformLayer \
    '

# busybox for the `cp` that brings the layer into a game pod; game images are distroless.
FROM busybox:1.37

COPY --from=build /workspace/layer/build/platform/ /platform/

USER 65532:65532
