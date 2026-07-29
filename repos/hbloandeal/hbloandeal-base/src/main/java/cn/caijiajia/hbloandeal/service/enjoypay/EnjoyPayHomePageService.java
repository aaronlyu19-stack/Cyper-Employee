package cn.caijiajia.hbloandeal.service.enjoypay;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.debitaccount.common.constant.DebitAccountChannel;
import cn.caijiajia.debitaccountengine.common.req.AccountQueryReq;
import cn.caijiajia.debitaccountengine.common.resp.AccountQueryResp;
import cn.caijiajia.debitaccountengine.feignclient.DebitAccountEngineFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.EnjoyPayConfig;
import cn.caijiajia.hbloandeal.bo.EnjoyPayRepaymentConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.enjoypay.EnjoyPayHomePageVo;
import cn.caijiajia.hbloandeal.service.enjoypay.support.EnjoyPaySupportService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.RateUtil;
import cn.caijiajia.loan.common.constants.bill.AmountTypeEnum;
import cn.caijiajia.loan.common.req.GetAccountReq;
import cn.caijiajia.loan.common.req.bill.BillSummaryReq;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.bill.BillSummaryResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class EnjoyPayHomePageService {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanBillFeignClientProxy loanBillDelegator;

    @Autowired
    private EnjoyPaySupportService supportService;

    @Autowired
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Autowired
    private EnjoyPayQrCodeService enjoyPayQrCodeService;

    @Autowired
    private DebitAccountEngineFeignClient debitAccountEngineFeignClient;

    @Autowired
    private AccountService accountService;

    private static final String REPAY_URL = "huanbei://enjoyPayRepay?productType=ENJOY_PAY";

    private static final String BILL_URL = "huanbei://enjoyPayBill";

    public EnjoyPayHomePageVo enjoyPayHomePage(String uid) {
        EnjoyPayHomePageVo enjoyPayHomePageVo;
        EnjoyPayConfig enjoyPayConfig = configs.getEnjoyPayConfig();

        //获取账单状态
        BillSummaryReq billSummaryReq = new BillSummaryReq(uid);
        BillSummaryResp billSummaryResp = loanBillDelegator.summary(billSummaryReq);

        //构建头部卡片
        enjoyPayHomePageVo = this.buildEnjoyPayTop(uid,billSummaryResp,enjoyPayConfig);

        //构建第二部分
        this.buildEnjoyPaySecond(uid,enjoyPayHomePageVo,billSummaryResp);

        //构建第三部分
        this.buildEnjoyPayThird(enjoyPayHomePageVo,billSummaryResp);

        //构建第四部分
        this.buildEnjoyPayFourth(enjoyPayHomePageVo,enjoyPayConfig);

        //是否显示首页二维码
        enjoyPayHomePageVo.setCodeCanHide(enjoyPayConfig.isCodeCanHide());

        //构建标题
        enjoyPayHomePageVo.setTitle(enjoyPayConfig.getTitle());

        //点击首页二维码是否要引导开户
        AccountQueryReq queryReq = new AccountQueryReq();
        queryReq.setUid(uid);
        queryReq.setDebitAccountBank(DebitAccountChannel.BXBANK);
//        AccountQueryResp accountResp = debitAccountEngineRpc.query(queryReq);
        AccountQueryResp accountResp = debitAccountEngineFeignClient.query(queryReq);
        enjoyPayHomePageVo.setAccountStatus(accountResp.getOpenStatus().name());

        //埋点trackName
        enjoyPayHomePageVo.setTrackName(supportService.buildTrackName(uid,accountResp));
        return enjoyPayHomePageVo;
    }

    /**
     * 还享花主页头部卡片
     */
    public EnjoyPayHomePageVo buildEnjoyPayTop(String uid,BillSummaryResp billSummaryResp,EnjoyPayConfig enjoyPayConfig) {
        EnjoyPayHomePageVo enjoyPayHomePageVo = new EnjoyPayHomePageVo();
        String availableAmount;
        String totalAmount;
        String rightPart;

        //获取账户额度信息
        List<AccountResp> accounts = accountService.listAccountLimits(GetAccountReq.builder()
                .uid(uid)
                .businessTypes(Lists.newArrayList(BusinessTypeEnum.ENJOY_PAY.name()))
                .groupId(101)
                .productId(100)
                .build(), true);
        if (CollectionUtils.isNotEmpty(accounts)) {
            availableAmount = TradeUtils.fenInteger2YuanBigDecimal(accounts.get(0).getAvailableLimit() > 0 ? accounts.get(0).getAvailableLimit() : 0).toString();
            totalAmount = TradeUtils.fenInteger2YuanBigDecimal(accounts.get(0).getLimit() > 0 ? accounts.get(0).getLimit() : 0).toString();
        } else {
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_LIMIT_ERROR, ErrorResponseConstants.ENJOY_PAY_LIMIT_ERROR_MSG);
        }

        if (null != billSummaryResp) {
            //出账日、还款日、免息期
            rightPart = buildRightPart(billSummaryResp,enjoyPayConfig);
        } else {
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_BILL_ERROR, ErrorResponseConstants.ENJOY_PAY_BILL_ERROR_MSG);
        }

        String interestRateStr = "";
        interestRateStr = getInterestRateStr(accounts, interestRateStr);

        EnjoyPayHomePageVo.TopCard topCard = EnjoyPayHomePageVo.TopCard.builder()
                .pictureUrl(enjoyPayConfig.getTopPictureUrl())
                .tips(interestRateStr)
                .availableAmount(availableAmount)
                .totalAmount(totalAmount)
                .rightPart(rightPart)
                .build();

        enjoyPayHomePageVo.setTopCard(topCard);
        return enjoyPayHomePageVo;
    }

    private String getInterestRateStr(List<AccountResp> accountList, String interestRateStr) {
        Map<String,String> feeRateSwitch = configs.getEnjoyPayHomeFeeRateSwitch();
        String change = feeRateSwitch.get("switch");
        if ("dayFeeRate".equals(change)){
            if (CollectionUtils.isEmpty(accountList)){
                interestRateStr = feeRateSwitch.get("defaultDayText");
            }else {
                List<JSONObject> jsonObjects = accountList.get(0).getFeeRateInfoList();
                double annualFeeRate = Double.valueOf(String.valueOf(jsonObjects.get(0).get("annualFeeRate")));
                annualFeeRate = annualFeeRate / 36000;
                interestRateStr = feeRateSwitch.get("dayText")+ RateUtil.formatDailyRate(BigDecimal.valueOf(annualFeeRate));
            }
        }else if("yearFeeRate".equals(change)){
            if (CollectionUtils.isEmpty(accountList)){
                interestRateStr = feeRateSwitch.get("defaultYearText");
            }else {
                List<JSONObject> jsonObjects = accountList.get(0).getFeeRateInfoList();
                double annualFeeRate = Double.valueOf(String.valueOf(jsonObjects.get(0).get("annualFeeRate")));
                annualFeeRate = annualFeeRate / 10000;
                interestRateStr = feeRateSwitch.get("yearText").replace("{$}",RateUtil.formatDailyRate(BigDecimal.valueOf(annualFeeRate)));
            }
        }
        return interestRateStr;
    }

    /**
     * 还享花主页第二部分卡片 String.valueOf(JSON.parseObject(e.getMessage()).get("message"))
     */
    public void buildEnjoyPaySecond(String uid,EnjoyPayHomePageVo enjoyPayHomePageVo,BillSummaryResp billSummaryResp) {
        Integer overPaymentAmount = 0;
        EnjoyPayHomePageVo.SecondCard secondCard = new EnjoyPayHomePageVo.SecondCard();
        try {
            //溢缴款账户
            List<GetBalanceResp> list = accountBalanceFeignClient.listBalances(uid,AccountTypeEnum.DEBIT,Lists.newArrayList(BizTypeCode.ENJOY_PAY.name()));
            if(CollectionUtils.isNotEmpty(list)){
                overPaymentAmount = list.get(0).getAvailableBalance();
                if (overPaymentAmount > 0){
                    secondCard.setOverpaymentTips("溢缴款"+TradeUtils.fenInteger2YuanBigDecimal(overPaymentAmount)+"，可用于还款时抵扣");
                }
            }
        }catch (Exception e){
            log.warn("accountBalanceRpc.listBalances fail uid:"+uid);
        }
        enjoyPayHomePageVo.setSecondCard(buildCashBottomInfo(billSummaryResp,overPaymentAmount,secondCard));
    }

    /**
     * 还享花主页第三部分卡片
     */
    public void buildEnjoyPayThird(EnjoyPayHomePageVo enjoyPayHomePageVo,BillSummaryResp billSummaryResp) {

        EnjoyPayRepaymentConfig enjoyPayRepaymentConfig = configs.getEnjoyPayRepaymentConfig();
        String fastRepayAmount = enjoyPayRepaymentConfig.getDefaultFastRepayRichText();//"<font size='14' color='#000000'>本期无待还</font>";
        String myBillContent = "您当前无账单";// "<font size='14' color='#000000'>当前无交易</font>";
        ButtonInfo fastRepayButton = ButtonInfo.builder().buttonDesc(enjoyPayRepaymentConfig.getNormalFastRepayButtonRichText()).url(REPAY_URL).disabled(false).build();
        ButtonInfo myBillButton = ButtonInfo.builder().buttonDesc(enjoyPayRepaymentConfig.getNormalMyBillButtonRichText()).url(BILL_URL).disabled(false).build();
        String iconDesc = "";
        String repayAmountStr="0.00";

        BillSummaryResp.RepayInfo repayInfo = billSummaryResp.getRepayInfo();

        if(null != repayInfo){
            Integer repayAmount = repayInfo.getAmount();
            if(null != billSummaryResp.getPayingAmount() && null != repayInfo.getAmount()){
                repayAmount = (repayInfo.getAmount() - billSummaryResp.getPayingAmount()) > 0 ? (repayInfo.getAmount() - billSummaryResp.getPayingAmount()) : 0;
            }
            repayAmountStr = TradeUtils.fenInteger2YuanBigDecimal(repayAmount).toString();
            if(AmountTypeEnum.EXCEED.equals(repayInfo.getAmountType())){
                myBillContent = "账单已逾期";
                fastRepayAmount = enjoyPayRepaymentConfig.getOverdueFastRepayRichText().replace("$",repayAmountStr);
                iconDesc = "已逾期"+repayInfo.getExceedDays()+"天";

            }else if(AmountTypeEnum.LEFT_AMOUNT.equals(repayInfo.getAmountType())){
                fastRepayAmount =  enjoyPayRepaymentConfig.getNormalFastRepayRichText().replace("$",repayAmountStr);//"<font size='14' color='#000000'>剩余应还"+repayAmountStr+"</font>";
                myBillContent = "本期已出账";
            }else if(AmountTypeEnum.NOT_OUT_ACCOUNT.equals(repayInfo.getAmountType())){
                fastRepayAmount = enjoyPayRepaymentConfig.getNormalFastRepayRichText().replace("$",repayAmountStr);//"<font size='14' color='#000000'>未出账金额"+repayAmountStr+"</font>";
                fastRepayButton.setButtonDesc(enjoyPayRepaymentConfig.getNormalFastRepayButtonRichText());
                if(null==billSummaryResp.getLastBillStatus()){
                    myBillContent = "上期账单已结清";
                }
            }
        }else {//快速还款+本期无待还：-> 本期待还账单
            fastRepayButton.setUrl("huanbei://enjoyPayBill?billTypeEnum=REPAY");
        }

        if(billSummaryResp.getPayingAmount() > 0){
            repayAmountStr = TradeUtils.fenInteger2YuanBigDecimal(billSummaryResp.getPayingAmount()).toString();
            fastRepayAmount = enjoyPayRepaymentConfig.getNormalFastRepayRichText().replace("$",repayAmountStr);
            fastRepayButton.setButtonDesc(enjoyPayRepaymentConfig.getRepayingFastRepayButtonRichText());
            fastRepayButton.setUrl(enjoyPayQrCodeService.buildBillJumpUrl());
        }
        EnjoyPayHomePageVo.ThirdCard thirdCard = EnjoyPayHomePageVo.ThirdCard.builder()
                .fastRepayAmount(fastRepayAmount)
                .iconDesc(iconDesc)
                .fastRepayButton(fastRepayButton)
                .myBillContent(myBillContent)
                .myBillButton(myBillButton)
                .build();
        enjoyPayHomePageVo.setThirdCard(thirdCard);
    }

    /**
     * 还享花主页第四部分卡片
     */
    public void buildEnjoyPayFourth(EnjoyPayHomePageVo enjoyPayHomePageVo,EnjoyPayConfig enjoyPayConfig) {

        String pictureUrl = "";
        String os = ParameterThreadLocal.getOs();
        if ("i".equals(os)){
            pictureUrl = enjoyPayConfig.getIosFourthImageUrl();
        }else if("a".equals(os)){
            pictureUrl= enjoyPayConfig.getAndroidFourthImageUrl();
        }

        EnjoyPayHomePageVo.FourthCard fourthCard = EnjoyPayHomePageVo.FourthCard.builder()
                .pictureUrl(pictureUrl)
                .jumpUrl(enjoyPayConfig.getFourthJumpUrl())
                .build();

        enjoyPayHomePageVo.setFourthCard(fourthCard);

    }

    /**
     * 出账日、还款日、免息期
     *
     * @return
     * @Param
     */
    public String buildRightPart(BillSummaryResp billSummaryResp,EnjoyPayConfig enjoyPayConfig) {
        Date outAccountDate = billSummaryResp.getOutAccountDate();
        Date repayDate = billSummaryResp.getRepayDate();
        StringBuilder sb = new StringBuilder();
        sb.append(enjoyPayConfig.getOutAccountDateRichText().replace("{$}",String.valueOf(DateUtil.getDayOfDate(outAccountDate))));
        sb.append(enjoyPayConfig.getRepayDateRichText().replace("{$}",String.valueOf(DateUtil.getDayOfDate(repayDate))));
       return sb.toString();
    }

    /**
     * 主页新加 立即提现按钮（build）
     * @Param
     * @return
     */
    public EnjoyPayHomePageVo.SecondCard buildCashBottomInfo (BillSummaryResp billSummaryResp,Integer overPaymentAmount,EnjoyPayHomePageVo.SecondCard secondCard){
        BillSummaryResp.RepayInfo repayInfo = billSummaryResp.getRepayInfo();
        Map<String,String> withdrawConfig = configs.getOverPaymentWithdrawConfig();
        String overPaymentWithdraw = (withdrawConfig == null || withdrawConfig.get("overPaymentWithdraw") == null)? "5000" : withdrawConfig.get("overPaymentWithdraw");
        String withDrawButtonDesc = withdrawConfig.get("withDrawButtonDesc");
        String withDrawButtonUrl = withdrawConfig.get("withDrawButtonUrl");
        String rePayButtonDesc = withdrawConfig.get("rePayButtonDesc");
        String rePayButtonUrl = withdrawConfig.get("rePayButtonUrl");
        if(null != repayInfo){
            if(AmountTypeEnum.EXCEED.equals(repayInfo.getAmountType())
                    || AmountTypeEnum.LEFT_AMOUNT.equals(repayInfo.getAmountType())
                    ||AmountTypeEnum.NOT_OUT_ACCOUNT.equals(repayInfo.getAmountType())){
                secondCard.setButtonDesc(rePayButtonDesc);
                secondCard.setButtonUrl(rePayButtonUrl);
                secondCard.setDisable(true);
            }else {
                if(overPaymentAmount >= Integer.valueOf(overPaymentWithdraw)){
                    secondCard.setButtonDesc(withDrawButtonDesc);
                    secondCard.setButtonUrl(withDrawButtonUrl);
                    secondCard.setDisable(false);
                    secondCard.setOverpaymentTips("溢缴款账户余额"+TradeUtils.fenInteger2YuanBigDecimal(overPaymentAmount));
                }else {
                    secondCard.setButtonDesc(rePayButtonDesc);
                    secondCard.setButtonUrl(rePayButtonUrl);
                    secondCard.setDisable(true);
                }
            }
        }else {
            if(overPaymentAmount >= Integer.valueOf(overPaymentWithdraw)){
                secondCard.setButtonDesc(withDrawButtonDesc);
                secondCard.setButtonUrl(withDrawButtonUrl);
                secondCard.setDisable(false);
                secondCard.setOverpaymentTips("溢缴款账户余额"+TradeUtils.fenInteger2YuanBigDecimal(overPaymentAmount));
            }else {
                secondCard.setButtonDesc(rePayButtonDesc);
                secondCard.setButtonUrl(rePayButtonUrl);
                secondCard.setDisable(true);
            }
        }
        return secondCard;
    }

}