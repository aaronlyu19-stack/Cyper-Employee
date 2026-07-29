package cn.caijiajia.channelcore.openapi.constant.xykd;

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
public enum ContractSceneType {
    /**
     * 授信页面合同
     */
    CREDIT("APPLY", 5, Lists.newArrayList(ContractTypeEnum.CREDIT_APPLY.name())),
    /**
     * 绑卡页面合同
     */
    BIND_CARD("BIND_CARD", 3, Lists.newArrayList(ContractTypeEnum.BIND_CARD.name())),
    /**
     * 借款页面合同
     */
    LEND("LOAN", 2, Lists.newArrayList(ContractTypeEnum.LEND.name())),
    /**
     * 还款已签署合同
     */
    REPAY_SIGN("REPAY", 4, Lists.newArrayList(SceneCodeEnum.APPLY_STEP.name(), SceneCodeEnum.BINDCARD_STEP.name(), SceneCodeEnum.LOAN_STEP.name())),
    /**
     * 权益产品合同
     */
    BENEFIT("BENEFIT", 6, Lists.newArrayList(ContractTypeEnum.EQUITY.name())),
    /**
     * AMC相关合同
     */
    AMC("AMC", 7, Lists.newArrayList(ContractTypeEnum.AMC.name())),
    ;
    private final String code;
    private final Integer hbCode;
    private final List<String> sceneCodes;

    public static ContractSceneType valueFrom(String code) {
        return Arrays.stream(ContractSceneType.values())
                .filter(contractType -> contractType.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
