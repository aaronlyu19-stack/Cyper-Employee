package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/14 10:31
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel("借款结果同步响应对象")
public class LendApplyResponse implements Serializable {

    private static final long serialVersionUID = -6888444133367328374L;

    @ApiModelProperty("响应码")
    private String code;

    @ApiModelProperty("响应信息")
    private String msg;

    @ApiModelProperty("借款流水号")
    private String bizSerial;

    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("外部订单号")
    private String thirdOrderNo;

    @ApiModelProperty("小贷订单号")
    private String orderNo;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("授信状态")
    private String lendStatus;

}
