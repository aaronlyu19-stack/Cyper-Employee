package cn.caijiajia.channelcoreapi.constants.contract;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 子场景协议
 *
 * @author shaowei.duan
 * @date 2025-06-15
 */
@Getter
@AllArgsConstructor
public enum ContractSubScene {

    LEND_BANK_AS("资方放款成功后", ContractScene.LOAN_STEP),
    APPLY_STEP("授信申请", ContractScene.APPLY_STEP);

    private final String desc;

    private final ContractScene contractScene;
}
