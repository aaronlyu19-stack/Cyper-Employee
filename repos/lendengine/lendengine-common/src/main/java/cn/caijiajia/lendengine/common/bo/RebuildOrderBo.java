package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author handian
 * @Date 2021/11/16 18:09
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("订单信息-重建订单")
public class RebuildOrderBo {

    @ApiModelProperty("实际放款订单号")
    private String orderNo;

    @ApiModelProperty("第一次放款订单号")
    private String firstOrderNo;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("申请时间")
    private Date applyTime;


}
