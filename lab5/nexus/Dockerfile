FROM eclipse-temurin:21-jre-noble

WORKDIR /opt/nexus

RUN curl -fsSL https://repo.maven.apache.org/maven2/org/sonatype/nexus/nexus-repository-core/3.88.0-08/nexus-repository-core-3.88.0-08.jar -o nexus.jar \
    && echo '17fa9c9044afebb7e45e60a31e28ab13232817bcfe30d70d1d1d958b8bf596dc  nexus.jar' | sha256sum -c - \
    && useradd --system --user-group --uid 200 --home-dir /nexus-data nexus \
    && install -d -o nexus -g nexus /nexus-data /nexus-data/javaprefs

RUN curl -fsSL https://codeload.github.com/sonatype/nexus-public/tar.gz/release-3.88.0-08 -o /tmp/nexus-source.tar.gz \
    && tar -xzf /tmp/nexus-source.tar.gz --strip-components=7 \
        nexus-public-release-3.88.0-08/assemblies/nexus-base-overlay/src/main/resources/overlay/etc \
    && rm /tmp/nexus-source.tar.gz

USER nexus
CMD ["java", "-Xms512m", "-Xmx768m", "-Dkaraf.data=/nexus-data", "-Djava.util.prefs.userRoot=/nexus-data/javaprefs", "-jar", "nexus.jar"]
