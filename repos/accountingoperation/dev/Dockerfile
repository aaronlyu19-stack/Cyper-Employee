FROM openshift/centos:7
MAINTAINER jianghaohai@lattebank.com

ENV SPRING_PROFILES_ACTIVE dev
ADD http://phoenix.apps01.ali-bj-dev01.shuheo.net/phoenix/contexts/${APP_NAME}/archives/artifact ${SPRING_HOME}/app.jar
