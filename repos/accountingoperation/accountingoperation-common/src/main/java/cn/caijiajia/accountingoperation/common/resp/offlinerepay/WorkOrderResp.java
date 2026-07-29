package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2019/1/9
 * Time:下午3:41
 *
 * @author:lilongsheng
 */
@ApiModel("挂销账：获取工单金额")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class WorkOrderResp {
    private Integer repayAmount;
}
