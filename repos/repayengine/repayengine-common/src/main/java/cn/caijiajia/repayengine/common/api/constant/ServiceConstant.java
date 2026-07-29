package cn.caijiajia.repayengine.common.api.constant;

/**
 * 服务地址
 * @description: 服务地址
 * @author: wuqingwu
 * @create: 2024/09/25 16:35
 */
public interface ServiceConstant {

    String SERVICE_NAME = "${feign.repayengineapi.name:xdrepayengine}";
    String ROOT_URL = "/${feign.repayengineapi.name:xdrepayengine}";
}
