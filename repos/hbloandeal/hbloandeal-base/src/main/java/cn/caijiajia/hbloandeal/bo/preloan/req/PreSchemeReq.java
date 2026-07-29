package cn.caijiajia.hbloandeal.bo.preloan.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * 预借款试算请求
 *
 * @author gyk
 * @date 2022/8/25 2:31 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreSchemeReq {

    @ApiModelProperty("是否全部借出")
    private boolean allLoanFlag;

    @ApiModelProperty("借款类型")
    private String lendType;

    @NotBlank(message = "业务类型不能为空")
    @ApiModelProperty("业务类型")
    private String bizType;

    @FlowNodeBizData(type = ContextBizDataType.UID)
    @ApiModelProperty("用户编码")
    private String uid;

    @NotEmpty(message = "金额不能为空")
    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @NotBlank(message = "借款生命周期不能为空")
    @ApiModelProperty("借款生命周期")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String loanLifeToken;

    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @NotEmpty(message = "期数不能为空")
    @ApiModelProperty("借款分期")
    private Integer stage;

    @ApiModelProperty("是否使用优惠券")
    private boolean useCoupon;

    @ApiModelProperty("优惠券ID")
    private String couponId;

    @ApiModelProperty("借款卡ID")
    private String lendCardId;

    @ApiModelProperty("还款卡ID")
    private String repayCardId;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("补件流水号,用于额度重审后预借款")
    private String limitReview;

    @ApiModelProperty("试算接口调用场景")
    private String trialSchemeSubScene;
}
