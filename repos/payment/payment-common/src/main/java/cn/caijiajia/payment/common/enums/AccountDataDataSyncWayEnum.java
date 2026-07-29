package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum AccountDataDataSyncWayEnum {

    FILE("FILE", "文件", null),
    JSON("JSON", "json报文", null),
    ;

    private String code;
    private String desc;
    private String serviceName;

    AccountDataDataSyncWayEnum(String code, String desc, String serviceName) {
        this.code = code;
        this.desc = desc;
        this.serviceName = serviceName;
    }

}
