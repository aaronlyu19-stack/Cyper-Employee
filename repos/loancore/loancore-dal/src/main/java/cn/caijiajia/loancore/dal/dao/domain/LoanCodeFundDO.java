package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.ActualLabelEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 资金账务码对象
 *
 * @author 1+7
 * @date 2024/8/18 2:12 PM
 */
@Getter
@Setter
@ToString
public class LoanCodeFundDO extends LoanCodeDO {

    /**
     * 应结标
     */
    private ActualLabelEnum dueLabel;
    /**
     * 实结标
     */
    private ActualLabelEnum actualLabel;
}
