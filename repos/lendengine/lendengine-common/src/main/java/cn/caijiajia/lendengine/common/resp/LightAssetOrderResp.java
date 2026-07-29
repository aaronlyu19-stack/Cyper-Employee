package cn.caijiajia.lendengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Name: cn.caijiajia.lendengine.common.resp<br>
 * Date: 2020-04-24<br>
 * Time: 17:21<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("轻资产查询返回")
public class LightAssetOrderResp {

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "流水号")
    private String bizSerial;

    @ApiModelProperty(value = "订单状态")
    private String lendStatus;

    @ApiModelProperty(value = "订单真实状态")
    private String applyStatus;

    @ApiModelProperty(value = "放款银行")
    private String assetBank;

    @ApiModelProperty(value = "资方资产编号")
    private String assetProductId;

    @ApiModelProperty(value = "期数")
    private Integer stage;

    @ApiModelProperty(value = "放款金额")
    private Integer lendAmount;

    @ApiModelProperty(value = "放款卡id")
    private String lendCardId;

    @ApiModelProperty(value = "accountType")
    private String accountType;

    @ApiModelProperty(value = "业务类型")
    private String bizType;

    @ApiModelProperty(value = "借款渠道")
    private String lendSource;

    @ApiModelProperty(value = "订单创建日期")
    private Date createdAt;

    @ApiModelProperty(value = "对客订单号")
    private String cusOrderNo;

}
