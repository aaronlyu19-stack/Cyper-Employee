package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款申请确认「还享花」请求")
public class ApplyLendReq extends LendBaseReq implements ILogExtend {

    @NotNull(message = "bizSerial不能为空")
    @ApiModelProperty(value = "业务编码")
    private String bizSerial;

    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;
    /**
     * 放款产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;
    /**
     * 借款金额
     */
    @NotNull(message = "lendAmount不能为空")
    @Min(1)
    @ApiModelProperty(value = "借款金额")
    private Integer lendAmount;

    /**
     * 还款卡id
     */
    @ApiModelProperty(value = "还款卡Id")
    private String repayCardId;

    /**
     * 产品
     */
    @ApiModelProperty(value = "产品")
    private String product;

    /**
     * 商户号
     */
    @ApiModelProperty(value = "商户号")
    private String merchantNo;

    /**
     * 期数
     */
    @ApiModelProperty(value = "期数")
    private Integer stage;

    /**
     * 大字段内容,扩展字段 暂时闪付用到 ，透传给风控审核
     */
    @ApiModelProperty(value = "大字段内容,扩展字段 暂时闪付用到 ，透传给风控审核")
    private Map<String, Object> extField;

    /**
     * 请求渠道，闪付交易有（WEBANK、BXBANK）
     */
    @ApiModelProperty(value = "请求渠道，闪付交易有（WEBANK、BXBANK）")
    private String requestSource;
    /**
     * 优惠券id
     */
    @ApiModelProperty(value = "优惠券Id")
    private String couponId;

    /**
     * productCd，目前仅用于bizType = ECOM_PAY的场景
     */
    @ApiModelProperty(value = "productCd，目前仅用于bizType = ECOM_PAY的场景")
    private String productCd;

    @Override
    public Map<String, Object> logExtend() {
        return LendengineCommonUtils.assemblingLogExtend(this);
    }
}
