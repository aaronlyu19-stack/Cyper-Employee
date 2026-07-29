package cn.caijiajia.accountingoperation.common.msg;

import cn.caijiajia.accountingoperation.common.resp.GetRepayReverseWorkOrderResp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * Name: RepayReverseMsg<br>
 * Date: 2018/5/21<br>
 * Time: 下午2:33<br>
 *
 * @author yaocheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepayReverseMsg {
    @NonNull
    private String workOrderNo;
    private GetRepayReverseWorkOrderResp repayReverseWorkOrder;

}
