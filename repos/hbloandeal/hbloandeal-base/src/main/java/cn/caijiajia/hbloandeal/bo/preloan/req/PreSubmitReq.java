package cn.caijiajia.hbloandeal.bo.preloan.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预借款提交请求
 *
 * @author gyk
 * @date 2022/8/25 2:31 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreSubmitReq {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    @ApiModelProperty("用户编码")
    private String uid;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("还款卡ID")
    private String repayCardId;

    @ApiModelProperty("借款卡ID")
    private String lendCardId;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("是否从贷中补件可选弹窗来")
    private Boolean isOptionalSupplement;

    @ApiModelProperty("金额")
    private Integer lendAmount;

    @ApiModelProperty("分期")
    private Integer stage;

    @ApiModelProperty("同意协议")
    private boolean agreePbcAgreement;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("补件流水号,用于额度重审后预借款")
    private String limitReview;
}
