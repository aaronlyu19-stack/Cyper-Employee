package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 借款试算
 */
@Getter
@Setter
public class LendTrialRequest {

    @ApiModelProperty("请求流水号")
    @NotBlank(message = "请求流水号不能为空")
    private String reqSerial;

    @ApiModelProperty("小贷uid")
    @NotBlank(message = "小贷uid不能为空")
    private String uid;

    @ApiModelProperty("资方-内部有默认值")
    private String assetBank;

    @ApiModelProperty("资金包-内部有默认值")
    private String assetId;

    /**
     * 金融产品
     */
    @ApiModelProperty(value = "产品编码，同产品工厂编码")
    @NotBlank(message = "产品编码不能为空")
    private String productCd;

    /**
     * 借款金额
     */
    @ApiModelProperty(value = "借款金额（分）")
    @NotNull(message = "lendAmount不能为空")
    @Min(1)
    private Integer lendAmount;

    /**
     * 分期
     */
    @ApiModelProperty(value = "分期")
    @NotNull(message = "stage不能为空")
    @Min(1)
    private Integer stage;

    @ApiModelProperty("借款时间")
    @NotNull(message = "借款时间不能为空")
    @JsonProperty
    private Date lendDate;

    /**
     * 放款周期
     */
    @ApiModelProperty("放款周期")
    private Integer cycleIntervalValue;

    /**
     * 客户风险定价(从pricing获取)
     */
    @ApiModelProperty("客户风险定价(从pricing获取)")
    @NotNull(message = "客户风险定价不能为空")
    private BigDecimal lendFeeRate;

    /**
     * 首期还款日
     */
    @ApiModelProperty("首期还款日")
    private Date firstRepaymentDate;

    /**
     * 还款方式
     */
    @ApiModelProperty("还款方式")
    private String repayMethod;

    @ApiModelProperty("是否联合贷")
    private Indicator jointLoan;

}
