package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum AccountDataDataGetWayEnum {

    DP("DP", "Dataphin", null),
    PAYGW("PAYGW", "报文网关", null),
    FILEGW("FILEGW", "文件网关", null),
    HTTP_IN("HTTP_IN", "HTTP接口推送", null),
    ;

    private String code;
    private String desc;
    private String serviceName;

    AccountDataDataGetWayEnum(String code, String desc, String serviceName) {
        this.code = code;
        this.desc = desc;
        this.serviceName = serviceName;
    }

}
