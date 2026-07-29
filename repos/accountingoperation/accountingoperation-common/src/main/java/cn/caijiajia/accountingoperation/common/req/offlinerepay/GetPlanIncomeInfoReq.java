package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import lombok.*;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class GetPlanIncomeInfoReq {
    /**
     * 工单号
     */
    @NotBlank(message = "工单号不能为空！")
    private String workOrderNo;

    /**
     * 订单号
     */
    private String orderNo;

}
