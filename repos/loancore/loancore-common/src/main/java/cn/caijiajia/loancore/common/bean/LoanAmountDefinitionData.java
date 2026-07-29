package cn.caijiajia.loancore.common.bean;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.LoanAmountDefinition;
import cn.caijiajia.loancore.common.type.LoanComponentType;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * 借据金额定义
 * @description: LoanAmountDefinitionData
 * @author: zfl
 * @create: 2026-01-08 11:29
 **/
@Getter
@AllArgsConstructor
@EqualsAndHashCode(of = {"componentType","amountType"})
public class LoanAmountDefinitionData {
    private final LoanComponentType componentType;
    private final ComponentAmountType amountType;

    /**
     * 创建
     *
     * @param definition 组成金额定义
     * @return 组成金额定义
     */
    public static LoanAmountDefinitionData instance(LoanAmountDefinition definition) {
        return new LoanAmountDefinitionData(definition.componentType(), definition.amountType());
    }
}
