package cn.caijiajia.loancore.component.bo.repay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 还款入账扣款单明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Getter
@Setter
@ToString
public class IncomeDetailBO {

    /**
     * 扣款流水号
     */
    private String extBizOrderId;
    /**
     * 扣款渠道
     */
    private String payChannel;
    /**
     * 扣款金额
     */
    private Integer repayAmount;
}
