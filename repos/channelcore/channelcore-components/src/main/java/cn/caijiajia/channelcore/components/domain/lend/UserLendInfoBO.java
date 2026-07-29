//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package cn.caijiajia.channelcore.components.domain.lend;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.constants.enums.TradeModel;
import cn.caijiajia.channelcore.vo.UserLendSubVo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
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
public class UserLendInfoBO {

    @ApiModelProperty("交易模式,假小贷；正常放款")
    private TradeModel tradeModel;

    /**
     * 借款金额
     */
    @ApiModelProperty(value = "借款金额（分）")
    private Integer lendAmount;

    /**
     * 分期
     */
    @ApiModelProperty(value = "分期")
    private Integer stage;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("手机号码")
    private String mobile;

    /**
     * 借款请求的父流水号，用于串联同一笔借款下的FBP订单和标准小贷订单，默认为loanLifeToken
     */
    @ApiModelProperty(value = "借款父流水号")
    private String parentBizSerial;


    /**
     * 业务类型：借款LOAN，预借款PRE_LOAN
     */
    @ApiModelProperty(value = "借款用途")
    private String lendPurpose;

    /**
     * 金融产品
     */
    @ApiModelProperty(value = "产品编码，同产品工厂编码")
    private String productCd;

    @ApiModelProperty("还享花时使用，参数用来判断是哪个二类户")
    private String product;

    @ApiModelProperty(value = "业务类型：CASH， DCP")
    private String bizType = "CASH";

    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;

    /**
     * 放款产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetId;

    /**
     * 担保公司
     */
    @ApiModelProperty(value = "担保公司")
    private String guaranteeCompany;


    /**
     * 子担保公司
     */
    @ApiModelProperty(value = "子担保公司")
    private String subGuaranteeCompany;


    /**
     * 职业信息
     */
    @ApiModelProperty(value = "职业信息")
    private String profession;


    @ApiModelProperty("借款时间")

    private Date lendDate;


    @ApiModelProperty("放款周期")
    private Integer cycleIntervalValue;

    @ApiModelProperty("客户风险定价(从pricing获取)")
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
     * 担保主体
     */
    private String collaborativeEntity;

    /**
     * 还款方式
     */
    @ApiModelProperty("还款方式")
    private String repayMethod;

    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
     * 放款时间
     */
    private Date lentTime;

    @ApiModelProperty("是否联合贷")
    private Indicator jointLoan;


    /**
     * 子订单信息
     */
    private List<UserLendSubVo> userLendSubVoList;

    /**
     * 渠道订单号
     */
    @ApiModelProperty(value = "渠道订单号")
    private String channelOrderNo;
}
