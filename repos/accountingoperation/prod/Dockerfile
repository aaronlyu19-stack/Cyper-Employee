FROM openshift/centos:7
MAINTAINER jianghaohai@lattebank.com

ENV SPRING_PROFILES_ACTIVE prod
ADD http://phoenix.cn-north-1a.prod.caijj.net/phoenix/contexts/$APP_NAME/archives/artifact ${SPRING_HOME}/app.jar
