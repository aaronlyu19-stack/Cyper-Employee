package cn.caijiajia.repayengine.service.impl.function;

import cn.caijiajia.accountingconfig.AccountingConfigProvider;
import cn.caijiajia.accountingconfig.common.req.userpay.FetchUserPayBizCodeReq;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.AssemblingEngineClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.LoanTagCalcExport;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.PayOffStatus;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.PayItem;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@Slf4j
@Service
public class RepayEngineFunctions {

    @Autowired
    private AccountingConfigProvider accountingConfigProvider;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private AssemblingEngineClient assemblingEngineClient;

    /**
     * 直接调用payment扣款需要的bizCode
     */
    public String getPaymentBizCode(DeductBillExtInfo extInfo, BankEnum assetBank) {
        // 福祺华夏特殊取值
        if (BankEnum.FUQIHXB.equals(assetBank)) {
            return getFuQiHXBBizCode(extInfo);
        }

        if (extInfo == null) {
            return assetBank.name();
        }

        if (dcpV2(extInfo)) {
            if (assetBank == BankEnum.FOCUS_LOAN) {
                return "ENJOY_FOCUS_LOAN";
            }
            return assetBank.name();
        }

        Optional<String> bizCodeOpt = calcBizCodeByLoanTag(assetBank, extInfo.getAssetId(), extInfo.getLoanTagCalcExport());
        if (bizCodeOpt.isPresent()) {
            return bizCodeOpt.get();
        }

        if (assetBank == null) {
            return "ENJOY_FOCUS_LOAN";
        }
        List<String> tagList = extInfo.fetchTagList();
        for (String tag : tagList) {
            if (StringUtils.equals(tag, BizTypeTag.ENJOY_PAY) || StringUtils.equals(tag,"FUN_PAY")) {
                return "ENJOY_FOCUS_LOAN";
            }
        }
        return assetBank.name();
    }

    public boolean dcpV2(DeductBillExtInfo extInfo) {
        if (extInfo == null) {
            return false;
        }
        return StringUtils.equals("V2", extInfo.getDcpFlag());
    }

    /**
     * Vh3.1.0流程判断
     */
    public boolean vh310(String grayVersion) {
        return StringUtils.equals(Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V3_1_0, grayVersion);
    }

    private Optional<String> calcBizCodeByLoanTag(BankEnum assetBank, String assetId, LoanTagCalcExport loanTagCalcExport) {
        if (assetBank == null || StringUtils.isBlank(assetId) || loanTagCalcExport == null || StringUtils.isBlank(loanTagCalcExport.getBizCodeFlag())) {
            return Optional.empty();
        }
        FetchUserPayBizCodeReq bizCodeReq = FetchUserPayBizCodeReq.builder()
                .bank(assetBank.name())
                .assetId(assetId)
                .allowNullResult(true)
                .label(loanTagCalcExport.getBizCodeFlag())
                .build();
        return Optional.ofNullable(accountingConfigProvider.fetchUserPayBizCode(bizCodeReq));
    }

    /**
     * 福祺华夏特殊逻辑
     * 分为2类：
     *   1. 逾期还款，提前结清 使用D0
     *   2. 提前还款，到期还款 使用D1
     */
    private String getFuQiHXBBizCode(DeductBillExtInfo extInfo) {
        String payOffStatus;
        // 逾期
        boolean exceed = !StringUtils.equals(ExceedStatus.M0.name(), extInfo.getExceedStatus());
        // 提前结清
        Boolean earlySettle = extInfo.getEarlySettle();
        boolean claimed = BooleanUtils.isTrue(extInfo.getClaimed());
        if (exceed) {
            payOffStatus = PayOffStatus.EXCEED_PAY_OFF.name();
        } else if (earlySettle != null && earlySettle) {
            payOffStatus = PayOffStatus.ORDER_EARLY_PAY_OFF.name();
        } else {
            // "提前非结清"和"到期还款"不太好判断，但是属于同一类，暂时这么写，不影响逻辑
            payOffStatus = PayOffStatus.PAY_OFF.name();
        }
        List<String> orderNoList = extInfo.getOrderRepayTrialList().stream().map(RepayTrialResp.OrderRepayTrial::getStageOrderNo).collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailByConditions(null, null, orderNoList, null);
        // 目前只支持单订单还款
        String bank = stageOrderWrapperList.get(0).getBank().name();
        String assetId = stageOrderWrapperList.get(0).getAssetId();
        FetchUserPayBizCodeReq bizCodeReq = FetchUserPayBizCodeReq.builder()
                .bank(bank).assetId(assetId).payOffStatus(payOffStatus).claimed(claimed).allowNullResult(true).build();
        return accountingConfigProvider.fetchUserPayBizCode(bizCodeReq);
    }



    public boolean simpleWeChatPay(List<PayItem> payToolList) {
        if (CollectionUtils.size(payToolList) == 1) {
            return payToolList.get(0).getPayType() == PayType.WECHAT_PAY;
        }
        return false;
    }

    public String findAliPayBizCode(DeductBillExtInfo extInfo, BankEnum assetBank) {
        if(BankEnum.SELF == assetBank){
            return Constant.MUTIL_BANK_BIZ_CODE;
        }
        return getPaymentBizCode(extInfo,assetBank);
    }

    /**
     * 判断是否支持灵活还款
     * @param productCd
     * @return
     */
    public boolean checkFreeRepayByProductCd(String productCd){
        PFProductItem productItem = assemblingEngineClient.queryProductInfoByProductCd(productCd);
        if(productItem == null || StringUtils.isBlank(productItem.getSupportAnyRepayInd())){
            return false;
        }
        return "Y".equals(productItem.getSupportAnyRepayInd());
    }

}
