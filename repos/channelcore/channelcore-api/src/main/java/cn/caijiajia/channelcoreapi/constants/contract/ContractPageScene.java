package cn.caijiajia.channelcoreapi.constants.contract;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * api查询协议页面枚举
 *
 * @author 黄士民
 * @date 2025/2/28 15:46
 */
@Getter
@AllArgsConstructor
public enum ContractPageScene {

    /**
     * 绑卡
     */
    BIND_CARD("绑卡页面", Lists.newArrayList(ContractScene.BINDCARD_STEP.name()), true),

    /**
     * 权益合同
     */
    EQUITY("权益合同", Lists.newArrayList(ContractScene.LOAN_STEP.name()), true),

    LEND("借款页面", Lists.newArrayList(ContractScene.LOAN_STEP.name()), true),

    CREDIT_APPLY("授信申请页面", Lists.newArrayList(ContractScene.APPLY_STEP.name()), true),
    /**
     * 贷后签章，包含了多个场景，需要循环调用协议系统
     */
    REPAY("贷后签章协议页面", Lists.newArrayList(ContractScene.APPLY_STEP.name(), ContractScene.BINDCARD_STEP.name(), ContractScene.LOAN_STEP.name()), false),

    ;

    /**
     * 描述
     */
    private final String desc;

    /**
     * 场景列表
     */
    private final List<String> sceneCodes;

    /**
     * 是否贷前页面
     */
    private final boolean isPreLoan;
}
