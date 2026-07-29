package cn.caijiajia.accountingoperation.common.req.remittance;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * date 2019/8/20
 * time 下午2:27
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("单笔退汇订单查询请求参数")
public class SingleQueryOrderReq {
    @ApiModelProperty("合同号")
    private String contractNo;

    @ApiModelProperty("资方订单号")
    private String dockingOrderNo;

    @ApiModelProperty("核心订单号")
    private String stageOrderNo;

    @ApiModelProperty("资金包，与资方订单号配合使用")
    private String bank;

}
