package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 优惠券是否可用入参
 *
 * @author huanghao
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "优惠券校验请求-不用传优惠券列表")
public class CouponFilterReq {

    /**
     * 用户uid
     */
    @ApiModelProperty("用户uid")
    @NotNull(message = "uid不能为空")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @ApiModelProperty("优惠券类型")
    private String type;

    @ApiModelProperty("活动code")
    private String campaignCode;

    @ApiModelProperty("模板code")
    private String templateCode;

    /**
     * dcp商城，闪付支付，代偿，现金分期，大额贷等等。。。。用于获取对应的处理类，不能为空
     */
    @ApiModelProperty("场景业务类型")
    @NotNull(message = "场景业务类型不能为空")
    private String businessType;

    /**
     * 交易业务类型
     * 还享花，商城，租机等等。。。用于券使用范围校验
     */
    @ApiModelProperty("交易业务类型")
    @NotNull(message = "交易业务类型不能为空")
    private String bizType;

    @ApiModelProperty("交易金额")
    @NotNull(message = "交易金额不能为空")
    private Integer transAmount;

    @ApiModelProperty("交易期数")
    private Integer transStage;

    @ApiModelProperty("交易类型")
    private String transType;

    @ApiModelProperty("闪付支付信息")
    private FlashPay flashPay;

    @ApiModelProperty("DCP支付信息")
    private EnJoyPay enJoyPay;

    @ApiModelProperty("资金方")
    private String assetBank;

    @ApiModelProperty("资金方产品")
    private String assetProductId;

    @ApiModelProperty("本次借款最大金额")
    private Integer maxAmount;

    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("产品productCd")
    private String productCd;

    @ApiModelProperty("借款流水号")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String loanLifeToken;

    @ApiModelProperty("当前次券过滤操作流水号，外部传入或者couponfront自行生成")
    private String bizSerial;

    @ApiModelProperty(value = "是否已使用权益")
    private Boolean hasUsedEquity;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlashPay {

        @ApiModelProperty("闪付二类户类型")
        @NotNull(message = "闪付二类户类型不能为空")
        private String flashPayType;

        @ApiModelProperty("闪付支付渠道")
        @NotNull(message = "闪付支付渠道不能为空")
        private String flashPayChannel;

        @ApiModelProperty("闪付支付商户名称")
        private String flashPayMerchant;


    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnJoyPay {

        @ApiModelProperty("DCP订单中商品id")
        private List<String> goodsIds;

        @ApiModelProperty("DCP订单中商品所在页面id")
        private List<String> pageIds;

    }
}
