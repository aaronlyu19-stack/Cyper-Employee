package cn.caijiajia.feecalculator.domain.bo;

import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.domain.bo.configs.AccountingConfigBo;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2020/5/10 13:47
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class LoanTrialBo {

    @ApiModelProperty("请求流水号")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String reqSerial;

    @ApiModelProperty("uid")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @DecimalMin(value = "0", inclusive = false, message = "本金必须大于0")
    @ApiModelProperty("放款本金;")
    private Integer principal;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("产品组")
    private String productGroupCd;

    @ApiModelProperty("产品")
    private String productCd;

    @ApiModelProperty("子产品")
    private String productSubCd;

    @ApiModelProperty("用户年化定价")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("实际用于计算的费率")
    private BigDecimal calcAnnualFeeRate;

    @ApiModelProperty("放款银行;试算放款银行")
    private String bank;

    @ApiModelProperty("放款银行;资产id")
    private String assetId;

    @ApiModelProperty("保费切线")
    private BigDecimal fundRate;

    @ApiModelProperty("资金成本")
    private BigDecimal capitalIRR;

    @ApiModelProperty("总期数")
    private Integer totalStage;

    @ApiModelProperty("优惠券")
    private Coupon coupon;

    @ApiModelProperty("借款日期")
    private Date lendDate;

    @ApiModelProperty("账户配置信息")
    private AccountConfig accountConfig;

    @ApiModelProperty("放款配置信息")
    private LendRule lendRule;

    @ApiModelProperty("车间统一配置对象")
    private AccountingConfigBo accountingConfigBo;

    @ApiModelProperty("账务配置")
    private AccountingProcess accountingProcess;

    @ApiModelProperty("产品组信息")
    private ProductGroup productGroup;

    @ApiModelProperty("产品信息")
    private Product product;

    @ApiModelProperty("子产品信息")
    private ProductSub productSub;

    @ApiModelProperty("资方还款计划，若有值则不再计算直接返回")
    public List<BankStagePlan> bankStagePlans;

    @ApiModelProperty("订单配置信息")
    private LoanConfigs loanConfigs;

    @ApiModelProperty("还款方式")
    private String assetRepayChannel;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum
     */
    @ApiModelProperty("借款试算场景")
    private String lendTrialScene;

    @ApiModelProperty("试算场景（动态视图）")
    private String flowScene;
}
