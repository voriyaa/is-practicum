FROM jenkins/jenkins:lts-jdk21

USER root
RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 python3-venv openssh-client sshpass \
    && rm -rf /var/lib/apt/lists/* \
    && python3 -m venv /opt/ansible \
    && /opt/ansible/bin/pip install --no-cache-dir ansible-core==2.19.11

ARG ALLURE_VERSION=2.46.2
RUN mkdir -p /opt/allure \
    && curl -fsSL "https://repo.maven.apache.org/maven2/io/qameta/allure/allure-commandline/${ALLURE_VERSION}/allure-commandline-${ALLURE_VERSION}.tgz" -o /tmp/allure.tgz \
    && tar -xzf /tmp/allure.tgz -C /opt/allure --strip-components=1 \
    && rm /tmp/allure.tgz

ENV PATH="/opt/ansible/bin:${PATH}"

USER jenkins
RUN jenkins-plugin-cli --plugins workflow-aggregator junit allure-jenkins-plugin:3.1.0
COPY jobs.groovy /usr/share/jenkins/ref/init.groovy.d/jobs.groovy
