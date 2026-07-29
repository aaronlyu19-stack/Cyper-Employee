package cn.caijiajia.hbloandeal.common.req;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2019/7/17
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "微信还款请求参数")
public class PrePayReq {

    @ApiModelProperty("30日支付类型：WeChat")
    private String thirdPayType;

    @ApiModelProperty("商品订单ID")
    private String goodsOrderId;

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("sessionID")
    private String sessionId;

    @ApiModelProperty("客户端IP")
    private String clientIp;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("借款流水id")
    private String orderId;

    @ApiModelProperty("还款分期计划流水id")
    private String stageOrderIdList;

    @ApiModelProperty("是否是打包支付")
    private Boolean isPackPay;

    @ApiModelProperty("交易流水")
    private String parentTransLogId;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("采集行为ID")
    private String behaviorId;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;
}
