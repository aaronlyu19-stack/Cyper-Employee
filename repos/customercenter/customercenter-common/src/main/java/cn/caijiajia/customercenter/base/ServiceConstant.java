package cn.caijiajia.customercenter.base;

public interface ServiceConstant {

    String SERVICE_NAME = "${feign.customercenter.name:customercenter}";

    String ROOT_URL = "/" + SERVICE_NAME;

    String VIEW_URL = ROOT_URL + "/operation/views";

}
