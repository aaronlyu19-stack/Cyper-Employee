package cn.caijiajia.hbloandeal.lend.v2.trialscheme;

import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.common.enums.NextStepConvenientEnum;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponent;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.AssetOpenAccountAgreement;
import cn.caijiajia.hbloandeal.lend.resp.BankRateInfo;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v3.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 *
 * @author Terry
 * @date 2019/9/30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrialSchemeV2Resp {

    @ApiModelProperty("全部借出标志")
    private String lendAllTag;

    @ApiModelProperty("借款金额提示信息（借款金额下方的提示话术,支持富文本,可能包含换行）")
    private String lendTipMarkdown;

    @ApiModelProperty("分期，还款方式，猜你会借")
    private TryLendV2Info tryLendV2Info;

    @ApiModelProperty("借款协议")
    private AssetLoanAgreementResp assetLoanAgreement;

    @ApiModelProperty("借款协议-利率信息")
    private RateInfo rateInfo;

    @ApiModelProperty("大地保险介绍")
    private AssetOpenAccountAgreement assetOpenAccountAgreement;

    @ApiModelProperty("借款卡信息")
    private LendCardDto lendCardInfoResp;

    @ApiModelProperty("放款机构信息")
    private LendBankDto lendBankDto;

    @ApiModelProperty("还款卡信息")
    private RepayCardDto repayCardInfoResp;

    @ApiModelProperty("卡列表相关开关")
    private CardListSwitch cardListSwitch;

    @ApiModelProperty("优惠券信息")
    private CouponDto couponDetailBo;

    @ApiModelProperty("保险信息")
    private InsureDto lendInsureBo;

    @ApiModelProperty("用户借款用途信息")
    private LendPurposeDto lendUseTypeBo;

    @ApiModelProperty("用户所在地信息")
    private LendLocationDto lendLocationDto;

    @ApiModelProperty("试算还款信息")
    private RepaymentInfoDto repayDetailBo;

    @ApiModelProperty("搭售信息")
    private Object tyingBo;

    @ApiModelProperty("上海银行职业选择")
    private UserProfessionBo userProfessionBo;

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

    @ApiModelProperty("收入信息")
    private IncomeInfo income;

    @ApiModelProperty("婚姻信息")
    private MarriageInfo marriage;

    @ApiModelProperty("银行信息")
    private CompanyInfo company;

    @ApiModelProperty("轻资产还款计划")
    private RepayPlanLightInfo repayPlanLightInfo;

    @ApiModelProperty("是否是轻资产重构流程")
    private boolean isLightProcess;

    @ApiModelProperty("优质用户专享")
    private UsersDiscountInfo usersDiscountInfo;

    @ApiModelProperty("H5还款方式")
    private H5RepaymentMethodInfo h5RepaymentMethodInfo;

    @ApiModelProperty("H5底部提交按钮文案")
    private String submitButtonText;

    //极速借款新增返回
    @ApiModelProperty("页面主标题")
    private String pageTitle;

    @ApiModelProperty("主标题背景图")
    private String backgroundPictureUrl;

    @ApiModelProperty("页面副标题")
    private String subTitle;

    @ApiModelProperty("标题下方栏位")
    private String belowTitleItem;

    @ApiModelProperty("借款金额")
    private ConvenientLendAmountInfo convenientLendAmountInfo;

    @ApiModelProperty("下一步枚举")
    private NextStepConvenientEnum nextStepConvenientEnum;

    @ApiModelProperty("底部按钮")
    private ConvenientLendSubmitButtonInfo convenientLendSubmitButtonInfo;

    @ApiModelProperty("倒计时模块")
    private CountDownTime countDownTime;

    @ApiModelProperty("倒计时底部按钮")
    private CountDownLendSubmitButtonInfo countDownLendSubmitButtonInfo;

    @ApiModelProperty("借款协议-资方利率信息")
    private BankRateInfo bankRateInfo;

    @ApiModelProperty("组件化列表信息")
    private List<LendLayoutComponent> layoutComponentList;

    @ApiModelProperty("是否走组件化标准流程")
    private boolean needComponentProcess = false;

    @ApiModelProperty("借款利率新格式返回")
    private LendRateResp lendRateResp;

    @ApiModelProperty("轻重标识")
    private String accountType;

    @ApiModelProperty("确认框信息")
    protected ConfirmInfo confirmInfo;

    @ApiModelProperty("卡栏位是否放在固定区")
    private boolean cardItemFixed = false;

    @ApiModelProperty("优惠券、优惠总计栏位是否独立展示")
    private boolean couponItemIndependent = false;
}
