package cn.caijiajia.channelcore.openapi.constant.nwd;

import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * <pre>
 * 合同展示类型
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdContractSceneType {
    /**
     * 借款申请类合同
     */
    CREDIT("APPLY", 5, Lists.newArrayList(ContractTypeEnum.CREDIT_APPLY.name())),
    /**
     * 绑卡页面合同
     */
    BIND_CARD("WITHHOLD", 3, Lists.newArrayList(ContractTypeEnum.BIND_CARD.name())),

    /**
     * 借款页面合同
     */
    LEND("LOAN", 2, Lists.newArrayList(ContractTypeEnum.LEND.name())),
    /**
     * 权益借款页面合同
     */
    LOANBENEFIT("LOANBENEFIT", 2, Lists.newArrayList(ContractTypeEnum.LEND.name())),

    /**
     * 权益合同
     */
    EQUITY("BENEFIT", 2, Lists.newArrayList(ContractTypeEnum.EQUITY.name())),

    /**
     * 还款已签署合同
     */
    REPAY_SIGN("REPAY", 4, Lists.newArrayList(SceneCodeEnum.APPLY_STEP.name(), SceneCodeEnum.BINDCARD_STEP.name(), SceneCodeEnum.LOAN_STEP.name())),

    ;
    private final String code;
    private final Integer hbCode;
    private final List<String> sceneCodes;

    /**
     * string转换为合同类型枚举
     *
     * @param code code
     * @return NwdContractSceneType
     */
    public static NwdContractSceneType valueFrom(String code) {
        return Arrays.stream(NwdContractSceneType.values())
                .filter(contractType -> contractType.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
