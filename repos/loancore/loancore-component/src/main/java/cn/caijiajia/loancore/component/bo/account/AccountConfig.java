package cn.caijiajia.loancore.component.bo.account;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.StmtRepayDayType;
import cn.caijiajia.loancore.config.parameter.bean.StmtMappingRepayDay;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 借款配置
 * 包括账务车间和产品配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/22
 */
@Getter
@Setter
@Accessors(chain = true)
public class AccountConfig {


    // == 还款日账单制配置 ==
    /**
     * 账单日参数
     */
    private String stmtRepayDateParameterNo;
    /**
     * 是否账单制
     */
    private Indicator stmt = Indicator.N;
    /**
     * 是否账单日规则
     */
    private Indicator supportStmtRepayDate = Indicator.N;
    /**
     * 账单日选项.
     */
    private StmtRepayDayType stmtRepayDayType;
    /**
     * 推算天数.
     */
    private Integer minusDays;
    /**
     * 还款日调整规则
     */
    private List<StmtMappingRepayDay> stmtMappingRepayDays;

}
