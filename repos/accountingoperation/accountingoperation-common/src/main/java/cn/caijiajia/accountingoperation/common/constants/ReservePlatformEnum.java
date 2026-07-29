package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ReservePlatformEnum {

    OP("O系统"),
    APP("客户端"),
    ARES("贷后"),
    ;

    private String desc;
}
