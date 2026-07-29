package cn.caijiajia.accountingoperation.common.resp;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Name: RepayReverseWorkOrderWithUidResp<br>
 * Date: 2018/5/18<br>
 * Time: 下午3:25<br>
 *
 * @author yaocheng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RepayReverseWorkOrderWithUidResp extends RepayReverseWorkOrderResp {
    private String uid;

    private Integer totalAmount;
}
