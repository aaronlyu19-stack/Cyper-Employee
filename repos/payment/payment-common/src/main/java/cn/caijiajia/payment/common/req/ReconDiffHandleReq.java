package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.ReconDiffHandlePlanEnum;
import cn.caijiajia.payment.common.constant.TransType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "对账差异处理请求")
public class ReconDiffHandleReq {

    @ApiModelProperty(value = "交易类型", example = "USER_PAY")
    @NotNull(message = "交易类型")
    private TransType transType;

    @ApiModelProperty(value = "修复方案")
    @NotNull(message = "修复方案")
    private ReconDiffHandlePlanEnum reconDiffHandlePlanEnum;

    @ApiModelProperty(value = "差异明细")
    @NotNull(message = "差异明细")
    private List<ReconDiffHandleDetailReq> reconDiffHandleDetailReqList;

}
