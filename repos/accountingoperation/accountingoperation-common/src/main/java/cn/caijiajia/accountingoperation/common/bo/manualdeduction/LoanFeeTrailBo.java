package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import cn.caijiajia.loanutil.bo.CardBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/07/03 19:19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanFeeTrailBo {
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 待还服务费
     */
    private Integer loanFee;
    /**
     * 默认还款卡号
     */
    private String LoanFeeDefaultDebitCardNo;
    /**
     * 服务费扣款卡列表
     */
    private List<CardBo> loanFeePayCardList;

}
