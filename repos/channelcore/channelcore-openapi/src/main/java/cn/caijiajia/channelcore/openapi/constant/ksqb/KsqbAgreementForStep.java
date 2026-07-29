package cn.caijiajia.channelcore.openapi.constant.ksqb;

import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 协议展示环节
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbAgreementForStep {
    CREDIT_APPLY("授信申请", Lists.newArrayList(ContractTypeEnum.CREDIT_APPLY.name())),
    LOAN_APPLY("借款申请", Lists.newArrayList(ContractTypeEnum.LEND.name())),
    BIND_BANK_CARD("绑定银行卡", Lists.newArrayList(ContractTypeEnum.BIND_CARD.name())),
    LOANED("贷后", Lists.newArrayList(SceneCodeEnum.APPLY_STEP.name(), SceneCodeEnum.BINDCARD_STEP.name(), SceneCodeEnum.LOAN_STEP.name())),
    ;

    private String desc;
    private final List<String> sceneCodes;

}
