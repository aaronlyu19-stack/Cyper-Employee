package cn.caijiajia.channelcoreapi.constants.contract;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 协议回传场景
 *
 * @author liuchenglong
 * @date 2025-09-08 14:20
 */
@Getter
@AllArgsConstructor
public enum ContractPostbackScene {


    AFTER_CREDIT_SUCCESS("授信成功后"),
    AFTER_LEND_SUCCESS("放款成功后"),

    ;

    /**
     * 描述
     */
    private final String desc;
}
