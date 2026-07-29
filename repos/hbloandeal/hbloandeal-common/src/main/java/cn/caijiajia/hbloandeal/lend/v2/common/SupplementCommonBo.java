package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 功能描述：
 * 贷中补件common Bo
 * 前置和后置均会用到
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/3/9 5:31 下午
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SupplementCommonBo {
    @ApiModelProperty("借款下一步动作")
    protected TryLendV2NextStep nextStep;

    @ApiModelProperty("确认框信息")
    protected ConfirmInfo confirmInfo;

    @ApiModelProperty("弹框信息")
    protected AlertInfo alertInfo;

    @ApiModelProperty("借款问卷公告信息")
    protected String announcement;

    @ApiModelProperty("贷中补件列表页信息")
    protected LoanSupplementInfo loanSupplementList;

    @ApiModelProperty("贷中补件补通讯录响应信息")
    protected ContactInfo contactInfo;

    @ApiModelProperty("贷中补件单个补件项退出拦截框信息")
    protected ExitInterceptInfo exitInterceptInfo;

    @ApiModelProperty("问卷调查")
    protected List<LoanQuestion> loanQuestions;

    @ApiModelProperty("补件唯一标识")
    protected String loanSupplementUniqueId;

    @ApiModelProperty("借款生命周期")
    protected String loanLifeToken;

    @ApiModelProperty("补通讯录优化标志")
    protected boolean needSupplementContact = false;

    @ApiModelProperty("MPAAS跳转字段")
    protected String mpaasRouteUrl;

    @ApiModelProperty("借款4.0新增补件后管制类型")
    protected String riskBlockType;

    @ApiModelProperty("补件后阻断确认框信息")
    protected ConfirmInfo blockConfirmInfo;

    @ApiModelProperty("补件后阻断弹框信息")
    protected AlertInfo blockAlertInfo;

    @ApiModelProperty("补件Toast信息")
    protected ToastInfo toastInfo;

    @ApiModelProperty("弱补场景下，剩余跳过次数")
    protected Integer supplementSkipUpperLimit;

    @ApiModelProperty("实际补件项,补件列表用逗号隔开")
    protected String needSupplementItem;
}
