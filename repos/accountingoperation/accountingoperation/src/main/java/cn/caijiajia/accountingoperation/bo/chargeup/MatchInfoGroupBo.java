package cn.caijiajia.accountingoperation.bo.chargeup;

import lombok.Getter;
import lombok.Setter;

import java.util.List;


/**
 * 订单匹配信息对象
 * @author xiayu
 */
@Getter
@Setter
public class MatchInfoGroupBo {

    /**
     * 组合号
     */
    private String groupNo;

    /**
     * 还款金额
     */
    private int amount;

    /**
     * 组合下的所有订单
     */
    private List<OrderMatchInfoBo> orderMatchInfoBoList;

    /**
     * 扣款信息
     */
    private List<DeductMatchInfoBo> deductMatchInfoBoList;



}
