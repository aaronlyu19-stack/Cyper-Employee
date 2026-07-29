package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Date:2019/1/9
 * Time:上午11:26
 *
 * @author:lilongsheng
 */
@ApiModel("重置分期请求")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ResetStagePlanReq {

    @ApiModelProperty("订单号列表")
    private List<String> stageOrderList;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("手机号")
    private String mobile;
}
