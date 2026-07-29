package cn.caijiajia.channelcore.difference.tckj.constants.contract;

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
 * 贷前协议
 * 1: 授信页面合同
 * 2: 绑卡页面合同
 * 3: 借款页面合同
 * 贷后签章
 * 4: 还款页面合同
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum ContractType {
    /**
     * 授信页面合同
     */
    CREDIT(1, 5, Lists.newArrayList(ContractTypeEnum.CREDIT_APPLY.name())),
    /**
     * 绑卡页面合同
     */
    BIND_CARD(2, 3, Lists.newArrayList(ContractTypeEnum.BIND_CARD.name())),
    /**
     * 借款页面合同
     */
    LEND(3, 2, Lists.newArrayList(ContractTypeEnum.LEND.name())),
    /**
     * 还款页面合同
     */
    REPAY(4, 4, Lists.newArrayList(SceneCodeEnum.APPLY_STEP.name(), SceneCodeEnum.BINDCARD_STEP.name(), SceneCodeEnum.LOAN_STEP.name())),

    ;
    private final Integer code;
    private final Integer hbCode;
    private final List<String> sceneCodes;

    public static ContractType valueFrom(Integer code) {
        return Arrays.stream(ContractType.values())
                .filter(contractType -> contractType.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
