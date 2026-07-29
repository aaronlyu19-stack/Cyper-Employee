package cn.caijiajia.accountingoperation.common.resp.negotiateRepayment;

import cn.caijiajia.accountingoperation.common.bo.OrderComponentsInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 协商还款申请返回体
 * @Date:Create: in 2023/11/16 15:58
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class NegotiateRepayApplyResp extends NegotiateRepayBaseResp{
    private static final long serialVersionUID = 4409735945197414033L;

    @ApiModelProperty(value = "申请流水号")
    private String bizSerial;

    @ApiModelProperty(value = "订单调整明细")
    private List<OrderComponentsInfo> orderComponentsInfos;

}
