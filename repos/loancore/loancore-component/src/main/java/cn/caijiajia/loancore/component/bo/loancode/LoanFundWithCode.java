package cn.caijiajia.loancore.component.bo.loancode;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 资金账务入账对象
 *
 * @author 1+7
 * @date 2024/8/19 5:20 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanFundWithCode {

    /**
     * 借据对象
     */
    private LoanFundDO loanFund;

    /**
     * 分期对象
     */
    private List<TermFundDO> termFundList;

    /**
     * 本次TC数据
     */
    private List<LoanCodeDO> loanCodeDOS;

    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;
}
