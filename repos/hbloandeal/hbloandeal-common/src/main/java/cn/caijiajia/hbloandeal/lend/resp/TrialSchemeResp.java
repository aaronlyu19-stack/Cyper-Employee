package cn.caijiajia.hbloandeal.lend.resp;

import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationDto;
import cn.caijiajia.hbloandeal.lend.v3.CompanyInfo;
import cn.caijiajia.hbloandeal.lend.v3.IncomeInfo;
import cn.caijiajia.hbloandeal.lend.v3.MarriageInfo;
import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * 试算
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrialSchemeResp {

    @ApiModelProperty("分期列表")
    private List<StageBo> stageBoList;

    @ApiModelProperty("还款明细")
    private RepayDetailBo repayDetailBo;

    @ApiModelProperty("还款方式")
    private List<RepaymentWayBo> repaymentWayBoList;

    @ApiModelProperty("优惠券信息")
    private CouponDetailBo couponDetailBo;

    @ApiModelProperty("资方token")
    private String bankInfoToken;

    @ApiModelProperty("是否强制使用优惠券")
    private Boolean forceUseCouponOrNot;

    @ApiModelProperty("保险信息")
    private InsureQueryResp lendInsureBo;

    @ApiModelProperty("搭售信息")
    private Object tyingBo;

    @ApiModelProperty("用户借款用途信息")
    private List<LendUseTypeBo> lendUseTypeBoList;

    @ApiModelProperty("用户借款所在地信息")
    private LendLocationDto lendLocationDto;

    @ApiModelProperty("用户借款用途描述")
    private String lendUseDesc;

    @ApiModelProperty("用户返回卡信息")
    private CardInfoResp cardInfoResp;

    @ApiModelProperty("放款资方")
    private String banks;

    @ApiModelProperty("放款产品")
    private String assetIds;

    @ApiModelProperty("判断此次试算结果是上一次还是当前的，当次、上次、无结果（枚举）")
    private Boolean lastRequestResult;

    @ApiModelProperty("日利率信息")
    private String dailyFeeRateDsp;

    @ApiModelProperty("二次路由结果信息")
    private String reRouteTip;

    @ApiModelProperty("二次路由触发条件")
    private String reRouteTipTriggerOpt;

    @ApiModelProperty("前后资方信息")
    private String frontAndBackBankInfo;

    @ApiModelProperty("上海银行职业选择")
    private List<UserProfessionVo>  userProfessionList;

    @ApiModelProperty("最大借款金额")
    private Integer maxAmount;

    @ApiModelProperty("最小借款金额")
    private Integer minAmount;

    @ApiModelProperty("借款协议")
    private AssetLoanAgreementResp assetLoanAgreement;

    @ApiModelProperty("联合借款描述")
    private String unionLendDesc;

    @ApiModelProperty("排队借款按钮")
    private ButtonBo lendButton;

    @ApiModelProperty("借款用途富文本")
    private String defaultLendPurposeContent;

    @ApiModelProperty("提交按钮置底标记")
    private Boolean fixedBottom;

    @ApiModelProperty("推荐分期条目")
    private RecommendStageInfoItem recommendStageInfoItem;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("收入信息")
    private IncomeInfo income;

    @ApiModelProperty("婚姻信息")
    private MarriageInfo marriage;

    @ApiModelProperty("公司信息")
    private CompanyInfo company;


    public boolean hasCouponList() {
        return CollectionUtils.isNotEmpty(this.getCouponDetailBo().getCouponBoList());
    }
}
