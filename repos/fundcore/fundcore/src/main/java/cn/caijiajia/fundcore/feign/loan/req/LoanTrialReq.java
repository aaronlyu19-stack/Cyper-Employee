package cn.caijiajia.fundcore.feign.loan.req;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.hibernate.validator.constraints.NotEmpty;
import org.hibernate.validator.constraints.ScriptAssert;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ScriptAssert(lang = "javascript",
        script = "_this.onlyAcceptHeavyAsset()",
        message = "只接受重资产业务类型")
@ApiModel("试算请求")
public class LoanTrialReq {

    /**
     * uid
     */
    @NotEmpty(message = "uid 不能够为空")
    private String uid;


    /**
     *
     */
    @DecimalMin(value = "0", inclusive = false, message = "本金必须大于0")
    @NotNull(message = "principal 不能够为空")
    @ApiModelProperty("放款本金;")
    private Integer principal;


    /**
     * 业务类型;只接受重资产业务类型
     */
    @NotNull(message = "businessType 不能够为空")
    @ApiModelProperty("业务类型;只接受重资产业务类型")
    private BusinessTypeEnum businessType;


    /**
     * 放款银行;试算放款银行
     */
    @ApiModelProperty("放款银行;试算放款银行")
    private String bank;


    /**
     * 总期数;
     */
    @NotNull(message = "totalStage 不能够为空")
    @ApiModelProperty("总期数;")
    private Integer totalStage;

    @ApiModelProperty("产品")
    private ProductEnum product;

    /**
     * 优惠券;用于计算优惠信息
     */
//    @ApiModelProperty("优惠券")
//    private Coupon coupon;

    @SuppressWarnings("unused")
    public boolean onlyAcceptHeavyAsset() {
        return this.businessType != null &&
                BooleanUtils.isTrue(this.businessType.isHeavyAsset());
    }


}
