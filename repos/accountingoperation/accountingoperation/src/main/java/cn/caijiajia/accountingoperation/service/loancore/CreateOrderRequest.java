package cn.caijiajia.accountingoperation.service.loancore;

import cn.caijiajia.loan.common.Coupon;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @ApiModelProperty("创建订单流水号")
    @NotBlank(message = "creationSerial 不能够为空")
    private String creationSerial;

    private String cjjId;

    @ApiModelProperty("uid")
    @NotBlank(message = "uid 不能够为空")
    private String uid;

    @ApiModelProperty("借款本金")
    @NotNull(message = "principal 不能够为空")
    private Integer principal;

    @ApiModelProperty("期数")
    @NotNull(message = "stage 不能够为空")
    private Integer stage;

    //    @NotBlank(message = "businessType 不能够为空")
    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("还款日计算规则")
    @NotNull(message = "repayDateRule 不能够为空")
    private RepayDateRule repayDateRule;

    @ApiModelProperty("费率,产品层配置时使用传入费率时才生效")
    private BigDecimal feeRate;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("产品id")
    private Integer productId;

    @ApiModelProperty("费率groupId")
    private Integer groupId;

    /* 押金金额 */
    @ApiModelProperty("享换机押金")
    private Integer deposit;

    /* 享换机第一期额外的费用 */
    @ApiModelProperty("享换机第一期额外的费用")
    private Integer extraPrincipal;

    @ApiModelProperty("产品")
    private String product;

    @ApiModelProperty("算息方式")
    private String feeType;

    private String fundClearingType;

    @ApiModelProperty("借款卡")
    private LendCard lendCard;

    @ApiModelProperty("优惠券")
    private Coupon coupon;

    @ApiModelProperty("银行")
    @NotBlank(message = "银行不能为空")
    private String bank;

    private JSONObject ext;

    @ApiModelProperty("资产id")
    private String assetId;

    @ApiModelProperty("订单类型")
    private OrderTypeEnum orderType;

    /**
     * 用于兼容逻辑，禁止外部调用方使用
     */
    @Deprecated
    @ApiModelProperty(hidden = true)
    private String originalOrderNo;

    /**
     * 用于兼容逻辑，禁止外部调用方使用
     */
    @Deprecated
    @ApiModelProperty(hidden = true)
    private Date originalCreatedAt;

    @ApiModelProperty("是否忽略额度处理")
    private Boolean ignoreLimit;

    @ApiModelProperty("客户订单号")
    private String cusOrderNo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendCard {
        @ApiModelProperty("卡ID")
        @Size(max = 50)
        private String id;
        @ApiModelProperty("卡类型")
        private String type;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayDateRule {
        private Integer interval;

        private String unit;

        private String ruleType;
    }
}
