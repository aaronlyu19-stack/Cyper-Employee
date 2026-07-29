package cn.caijiajia.hbloandeal.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2019/3/16
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "获取储蓄卡列表请求参数")
public class DebitCardReq {
    @ApiModelProperty("用户ID")
    String uid;
    @ApiModelProperty("放款资金方")
    String bank;
    @ApiModelProperty("资金方产品ID")
    String assetId;
    @ApiModelProperty("type")
    String type;
    @ApiModelProperty("productType")
    String productType;
}
