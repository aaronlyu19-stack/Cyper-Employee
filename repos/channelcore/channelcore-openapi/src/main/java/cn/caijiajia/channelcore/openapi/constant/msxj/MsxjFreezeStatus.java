package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 冻结状态
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjFreezeStatus {

    TEMPORARY("001", "临时冻结"),
    PERMANENT("002", "永久冻结"),

    ;


    private final String code;
    private final String msg;
}
