package cn.caijiajia.feecalculator.common.v2.req.loan;

import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.productconfig.common.bo.Coupon;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2020/5/9 09:45
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("放款试算入参")
public class LoanTrialReq {

    @ApiModelProperty("请求流水号;")
    private String reqSerial;

    @ApiModelProperty("uid")
    @NotEmpty(message = "uid 不能够为空")
    private String uid;

    @DecimalMin(value = "0", inclusive = false, message = "本金必须大于0")
    @NotNull(message = "借款本金principal 不能够为空")
    @Min(0)
    @ApiModelProperty("借款本金;")
    private Integer principal;

    @NotNull(message = "业务类型businessType 不能够为空")
    @ApiModelProperty("业务类型")
    private String businessType;

    @NotNull(message = "产品组productGroupCd 不能够为空")
    @ApiModelProperty("产品组")
    private String productGroupCd;

    @NotNull(message = "产品productCd 不能够为空")
    @ApiModelProperty("产品")
    private String productCd;

    @NotNull(message = "子产品productSubCd 不能够为空")
    @ApiModelProperty("子产品")
    private String productSubCd;

    @ApiModelProperty("借款日期")
    @NotNull(message = "借款日期lendDate 不允许为空")
    private Date lendDate;

    @NotNull(message = "annualFeeRate 不能为空")
    @ApiModelProperty("用户年化定价")
    @Max(value = 1,message = "annualFeeRate不能大于1")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("放款银行;试算放款银行")
    private String bank;

    @ApiModelProperty("放款银行;资产id")
    private String assetId;

    @ApiModelProperty("保费切线；小数格式")
    private BigDecimal fundRate;

    @NotNull(message = "totalStage 不能够为空")
    @ApiModelProperty("总期数")
    private Integer totalStage;

    @ApiModelProperty("优惠券")
    private Coupon coupon;

    @ApiModelProperty("账户配置信息")
    private AccountConfig accountConfig;

    @ApiModelProperty("资方还款计划，若有值则不再计算直接返回")
    public List<BankStagePlan> bankStagePlans;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum
     */
    @ApiModelProperty("借款试算场景")
    private String lendTrialScene;

    @ApiModelProperty("扩展字段")
    private JSONObject extInfo;

    @ApiModelProperty("试算场景（动态视图）")
    private String flowScene;

}
