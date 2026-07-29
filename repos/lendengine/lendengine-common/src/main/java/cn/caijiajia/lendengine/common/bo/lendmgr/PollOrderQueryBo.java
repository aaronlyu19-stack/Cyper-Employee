package cn.caijiajia.lendengine.common.bo.lendmgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Name: cn.caijiajia.lendengine.common.bo.lendmgr<br>
 * Date: 2020-04-13<br>
 * Time: 17:35<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("轮询订单摩卡查询返回Bo")
public class PollOrderQueryBo {

    @ApiModelProperty(value = "UID")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "业务类型")
    private String businessType;

    @ApiModelProperty(value = "放款机构")
    private String bank;

    @ApiModelProperty(value = "放款机构名称")
    private String bankName;

    @ApiModelProperty(value = "资产名称")
    private String assetProduct;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "状态中文")
    private String statusDesc;

    @ApiModelProperty(value = "创建时间")
    private String createdAt;

    @ApiModelProperty(value = "更新时间")
    private String updatedAt;
}
