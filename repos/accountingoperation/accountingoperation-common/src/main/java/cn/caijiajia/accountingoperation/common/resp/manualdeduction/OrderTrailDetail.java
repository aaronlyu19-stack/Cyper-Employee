package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/12/12 16:00
 */
@Getter
@Setter
public class OrderTrailDetail {

    @ApiModelProperty("结果是否成功")
    private boolean result = true;

    @ApiModelProperty("错误信息")
    private String msg;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("分期列表")
    private List<PlanInfo> planInfos;


}
