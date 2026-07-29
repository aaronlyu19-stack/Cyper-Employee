package cn.caijiajia.hbloandeal.lend.v2.trylend;

import cn.caijiajia.event.common.BFFEventDto;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Created by Terry on 2019/9/27.
 * <p>
 * TODO: 问题:
 * 1. 如果切换还款方式或者期数,可能导致可借金额范围的变化
 * 1. 如果与用户当前输入的金额由冲突,应该如何处理
 * 2. 借款提示文字该如何展示?在借款提示文字区域可能已展示其他服务端返回的提示信息;需要确认提示文字区域的展示逻辑;
 */
@Getter
@Setter
@NoArgsConstructor
public class TryLendV2Resp extends SupplementCommonBo {
    @ApiModelProperty("借款相关信息")
    private TryLendV2Info lendInfo;

    @ApiModelProperty("走旧借款流程时，响应的数据")
    private TryLendResp oldProcessResp;

    @ApiModelProperty("是否自动试算")
    private boolean needAutoTrialScheme;

    @ApiModelProperty("自动试算金额")
    private Integer autoTrialSchemeAmount;

    @ApiModelProperty("轻重类型")
    private String accountType;

    @ApiModelProperty("拦截码")
    private String reasonCode;

    @ApiModelProperty("拦截原因")
    private String reasonDesc;

    @ApiModelProperty("埋点规则")
    private List<BFFEventDto> events;

    @ApiModelProperty("页面布局编码")
    private String layoutCode;

    @ApiModelProperty("页面布局版本")
    private Integer layoutVersion;

    @Builder(toBuilder = true)
    public TryLendV2Resp(TryLendV2NextStep nextStep, ConfirmInfo confirmInfo, AlertInfo alertInfo,
                         String announcement, LoanSupplementInfo loanSupplementList, ContactInfo contactInfo,
                         ExitInterceptInfo exitInterceptInfo, List<LoanQuestion> loanQuestions, String loanSupplementUniqueId,
                         String loanLifeToken, TryLendV2Info lendInfo, TryLendResp oldProcessResp, boolean needAutoTrialScheme,
                         boolean needSupplementContact, String mpaasRouteUrl, String riskBlockType, ConfirmInfo blockConfirmInfo,
                         AlertInfo blockAlertInfo, Integer autoTrialSchemeAmount, ToastInfo toastInfo,Integer supplementSkipUpperLimit,
                         String needSupplementItem, String accountType) {
        super(nextStep, confirmInfo,alertInfo, announcement, loanSupplementList, contactInfo, exitInterceptInfo, loanQuestions, loanSupplementUniqueId,
                loanLifeToken,needSupplementContact,mpaasRouteUrl,riskBlockType,blockConfirmInfo,blockAlertInfo,toastInfo,supplementSkipUpperLimit,needSupplementItem);
        this.lendInfo = lendInfo;
        this.oldProcessResp = oldProcessResp;
        this.needAutoTrialScheme = needAutoTrialScheme;
        this.autoTrialSchemeAmount = autoTrialSchemeAmount;
        this.accountType = accountType;
    }
}
