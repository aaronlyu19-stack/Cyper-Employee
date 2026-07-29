package cn.caijiajia.accountingoperation.common.resp.accountadjust.customer;

import cn.caijiajia.accountingoperation.common.bo.OrderComponentsInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-19 15:13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StartWorkOrderResp implements Serializable {
    private static final long serialVersionUID = -6793848559229727547L;

    @ApiModelProperty("调账工单号")
    private String workOrderNo;

    @ApiModelProperty("bpm工单号")
    private String bpmNo;

    @ApiModelProperty(value = "订单调整明细")
    private List<OrderComponentsInfo> orderComponentsInfos;
}
