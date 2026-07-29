package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.Page;
import lombok.*;

/**
 * @author LiLinZhi
 * @date 2018-05-08 下午12:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RepayReverseWorkOrderResp extends Page<IncomeTradeResp> {

    private String uid;

    private Integer totalAmount;
}
