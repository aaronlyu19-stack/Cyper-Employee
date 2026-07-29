package cn.caijiajia.loancore.component.bo.lend;

import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Setter
@Getter
@Accessors(chain = true)
public class ZhxFundCfgBo {
    /**
     * 担保公司
     */
    private String guaranteeCompany;
    /**
     * 真实资金成本
     */
    private BigDecimal realFundCostIntRate;
    /**
     * 担保模式
     */
    private GuaranteeModelEnum guaranteeModel;
}
