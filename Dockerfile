# ==========================================
# STAGE 1: Build (Kompilasi Kode)
# ==========================================
FROM eclipse-temurin:22-jdk AS builder
WORKDIR /app

# Salin file konfigurasi Gradle
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./

# Salin seluruh source code microservices
COPY . .

# Argumen dinamis untuk menentukan modul mana yang akan di-build
ARG MODULE_NAME
# Build modul menjadi file .jar (Melewati testing agar build cepat)
RUN ./gradlew :${MODULE_NAME}:bootJar -x test --no-daemon

# ==========================================
# STAGE 2: Runtime (Menjalankan Aplikasi)
# ==========================================
FROM eclipse-temurin:22-jdk
WORKDIR /app

ARG MODULE_NAME
# Mengambil hasil .jar dari stage builder
COPY --from=builder /app/${MODULE_NAME}/build/libs/*.jar app.jar

# Menjalankan aplikasi
ENTRYPOINT ["java", "-jar", "app.jar"]