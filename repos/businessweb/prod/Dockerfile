# managed by openshift
FROM openshift/openresty

ENV SERVER_PORT=80 MGR_PORT=81 DNS_SERVER="100.100.2.136"


RUN /usr/local/openresty/luajit/bin/luarocks install lua-resty-http
ADD nginx.conf /usr/local/openresty/nginx/conf/nginx.conf
ADD conf.d /usr/local/openresty/nginx/conf/conf.d

WORKDIR /deploy
ADD http://bettercds.apps02.ali-bj-prd01.shuheo.net/bettercds/products/download/$APP_NAME?r_c=SHUHE_SIT&env=prod $APP_NAME.tgz
RUN tar -zxvf $APP_NAME.tgz && mkdir $APP_NAME && mv dist/* $APP_NAME
