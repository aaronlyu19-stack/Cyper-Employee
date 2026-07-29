//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package cn.caijiajia.channelcore.vo;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.constants.enums.TradeModel;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 借款信息
 * @author xiayu
 */
@Getter
@Setter
@ApiModel("借款信息")
public class UserLendInfoVo {

    @ApiModelProperty("交易模式,假小贷；正常放款")
    @NotBlank(message = "交易模式不能为空")
    private TradeModel tradeModel;


    /**
     * 借款请求的父流水号，用于串联同一笔借款下的FBP订单和标准小贷订单，默认为loanLifeToken
     */
    @ApiModelProperty(value = "借款父流水号")
    private String parentBizSerial;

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


    /**
     * 业务类型：借款LOAN，预借款PRE_LOAN
     */
    @ApiModelProperty(value = "借款用途")
    @NotBlank(message = "借款用途不能为空")
    private String lendPurpose;

    /**
     * 金融产品
     */
    @ApiModelProperty(value = "产品编码，同产品工厂编码")
    @NotBlank(message = "产品编码不能为空")
    private String productCd;

    @ApiModelProperty("还享花时使用，参数用来判断是哪个二类户")
    private String product;

    @ApiModelProperty(value = "业务类型：CASH， DCP")
    private String bizType;

    /**
     * 担保公司
     */
    @ApiModelProperty(value = "担保公司")
    private String guaranteeCompany;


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
     * 外部综合费率
     */
    @ApiModelProperty("外部综合费率")
    private BigDecimal externalComprehensiveRate;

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

    /**
     * 担保主体
     */
    @ApiModelProperty("担保主体")
    private String collaborativeEntity;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("是否联合贷")
    private Indicator jointLoan;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("子订单信息")
    @Valid
    private List<UserLendSubVo> userLendSubVoList;

    /**
     * 渠道订单号
     */
    @ApiModelProperty(value = "渠道订单号")
    private String channelOrderNo;

}
