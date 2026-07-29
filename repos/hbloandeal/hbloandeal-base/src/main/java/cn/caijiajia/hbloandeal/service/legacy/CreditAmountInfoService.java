package cn.caijiajia.hbloandeal.service.legacy;

import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanBank;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.bo.legacy.*;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.PendingRepaymentService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountLimitsService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.service.raisecredit.RaiseCreditService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.bo.LimitComponent;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.req.loan.PendingRepaymentReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.pendingrepayment.PendingRepaymentResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Created by Terry on 2019/11/7.
 */
@Service
@Slf4j
public class CreditAmountInfoService {

    @Autowired
    private Configs configs;

    @Autowired
    private RaiseCreditService raiseCreditService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private CommonService commonService;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private LoanOrderFeignClientProxy loanStagePlanFeignClient;

    @Autowired
    private AccountLimitsService accountLimitsService;

    public CreditAmountInfoVoV2 getCreditAmountInfoV2(String uid) {
        CreditAmountInfoVo creditAmountInfoVo = getCreditAmountInfo(uid);
        List<CreditAmountInfoVo.AmountInfo> amountInfoList = creditAmountInfoVo.getAmountInfoList();
        List<List<CreditAmountInfoVo.AmountInfo>> list = Lists.newArrayList();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(amountInfoList)) {
            List<CreditAmountInfoVo.AmountInfo> hugeLoanList = Lists.newArrayList();
            List<CreditAmountInfoVo.AmountInfo> enjoyPayList = Lists.newArrayList();
            List<CreditAmountInfoVo.AmountInfo> impRestList = Lists.newArrayList();

            Iterator<CreditAmountInfoVo.AmountInfo> iterator = amountInfoList.iterator();
            while (iterator.hasNext()) {
                CreditAmountInfoVo.AmountInfo amountInfo = iterator.next();
                if (org.apache.commons.lang3.StringUtils.equals(amountInfo.getTitle(), configs.getAmountInfoConfig().getHlConfig().getTitle())) {
                    hugeLoanList.add(amountInfo);
                    iterator.remove();
                } else if (org.apache.commons.lang3.StringUtils.equals(amountInfo.getTitle(), configs.getAmountInfoConfig().getEnjoyPayConfig().getTitle())) {
                    enjoyPayList.add(amountInfo);
                    iterator.remove();
                }  else if (org.apache.commons.lang3.StringUtils.equals(amountInfo.getTitle(), configs.getAmountInfoConfig().getImpRestConfig().getTitle())) {
                    impRestList.add(amountInfo);
                    iterator.remove();
                }
            }
            list.add(amountInfoList);
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(hugeLoanList)) {
                list.add(hugeLoanList);
            }
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(enjoyPayList)) {
                list.add(enjoyPayList);
            }
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(impRestList)) {
                list.add(impRestList);
            }
        }
        return CreditAmountInfoVoV2.builder()
                .amountDetailList(creditAmountInfoVo.getAmountDetailList())
                .availableAmount(creditAmountInfoVo.getAvailableAmount())
                .functionInfoList(creditAmountInfoVo.getFunctionInfoList())
                .respTip(creditAmountInfoVo.getRespTip())
                .totalAmount(creditAmountInfoVo.getTotalAmount())
                .amountInfoList(list)
                .build();
    }

    public CreditAmountInfoVo getCreditAmountInfo(String uid) {

        Integer businessLoanSwitch = configs.getBusinessLoanSwitchConfig();
        boolean isShowHugeLoan = AppVersionConfig.supported(AppVersionEnum.HUGE_LOAN, configs);
        boolean isShowEnjoyPay = AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs);
        boolean isShowImpRest = AppVersionConfig.supported(AppVersionEnum.HB_IMPREST, configs);
        boolean isShowBusinessLoan = AppVersionConfig.supported(AppVersionEnum.BUSINESS_LOAN, configs);
        LimitDetailResp limitDetailResp;
        if (isShowHugeLoan) {
            limitDetailResp = accountLimitsService.calcLimitDetail(uid, null);
        } else {
            limitDetailResp = accountLimitsService.calcLimitDetail(uid, false);
        }

        if (limitDetailResp == null) {
            limitDetailResp = LimitDetailResp.builder().totalLimit(LimitComponent.builder().limit(0).availableLimit(0).build()).build();
        }

        BizTypeLimit btLimit = LimitDetailResp.getBizTypeLimit(limitDetailResp, BizTypeCode.BALANCE_TRANSFER.name());
        BizTypeLimit ctLimit = LimitDetailResp.getBizTypeLimit(limitDetailResp, BizTypeCode.CREDIT_TRANSACTION.name());
        BizTypeLimit cashLimit = LimitDetailResp.getBizTypeLimit(limitDetailResp, BizTypeCode.CASH.name());
        BizTypeLimit hugeLoanLimit = LimitDetailResp.getBizTypeLimit(limitDetailResp, BizTypeCode.HUGE_LOAN.name());
        BizTypeLimit enjoyPayLimit = LimitDetailResp.getBizTypeLimit(limitDetailResp, cn.caijiajia.cardengine.common.constant.BizTypeCode.ENJOY_PAY.name());
        BizTypeLimit impRestLimit = LimitDetailResp.getBizTypeLimit(limitDetailResp, BizTypeCode.HB_IMPREST.name());
        BizTypeLimit businessLoanLimit = LimitDetailResp.getBizTypeLimit(limitDetailResp, BusinessTypeEnum.BUSINESS_LOAN.name());

        //新版我的额度页使用明细（since借现金）
        // 仅展示该账户的可用额度（包括重资产+轻资产）
        AmountInfoConfig amountInfoConfig = configs.getAmountInfoConfig();

        LargeLoanAmountInfo largeLoanAmountInfo = null;
        if (isShowHugeLoan) {
            largeLoanAmountInfo = calcLargLoanAmountInfo(uid);
        }

        // 代还账户额度信息,largeLoanAmountInfo:null不含中原消费账户,非null:含中原消费账户
        CreditAmountInfoVo.AmountInfo btAmountInfo = getBtAmountInfo(uid, largeLoanAmountInfo, btLimit.getTotalLimit().getLimit(), btLimit.getTotalLimit().getAvailableLimit(), amountInfoConfig, cashLimit.getLightLimit().getLimit());
        // 借现金账户额度信息,largeLoanAmountInfo:null不含中原消费账户,非null:含中原消费账户
        CreditAmountInfoVo.AmountInfo cashAmountInfo = getCashAmountInfo(uid, largeLoanAmountInfo, cashLimit.getTotalLimit().getLimit(), cashLimit.getTotalLimit().getAvailableLimit(), amountInfoConfig, cashLimit.getLightLimit().getLimit());
        //小微贷额度信息
        List<CreditAmountInfoVo.AmountInfo> amountInfoList = Lists.newArrayList(btAmountInfo, cashAmountInfo);
        CreditAmountInfoVo.AmountInfo businessAmountInfo = null;
        if(isShowBusinessLoan && businessLoanSwitch == 0){
            businessAmountInfo = getAmountInfo(businessLoanLimit.getTotalLimit().getLimit(), businessLoanLimit.getTotalLimit().getAvailableLimit(), amountInfoConfig, amountInfoConfig.getBusinessLoanConfig().getTitle(),  amountInfoConfig.getBusinessLoanConfig().getImageUrl());
            if (null != businessAmountInfo){
                amountInfoList.add(businessAmountInfo);
            }
        }
        // 白条账户额度信息
        CreditAmountInfoVo.AmountInfo ctAmountInfo = getAmountInfo(ctLimit.getTotalLimit().getLimit(), ctLimit.getTotalLimit().getAvailableLimit(), amountInfoConfig, lpFunctions.changeCtTitle(amountInfoConfig.getCtConfig().getTitle(), false), amountInfoConfig.getCtConfig().getImageUrl());
        amountInfoList.add(ctAmountInfo);

        if (isShowHugeLoan) {
            CreditAmountInfoVo.AmountInfo hlAmountInfo = getHlAmountInfo(largeLoanAmountInfo, hugeLoanLimit, amountInfoConfig);
            amountInfoList.add(hlAmountInfo);
        }

        if (isShowEnjoyPay) {
            CreditAmountInfoVo.AmountInfo enjoyPayAmountInfo = getAmountInfo(enjoyPayLimit.getTotalLimit().getLimit(), enjoyPayLimit.getTotalLimit().getAvailableLimit(), amountInfoConfig, amountInfoConfig.getEnjoyPayConfig().getTitle(), amountInfoConfig.getEnjoyPayConfig().getImageUrl());
            amountInfoList.add(enjoyPayAmountInfo);
        }

        if (isShowImpRest && impRestLimit.getTotalLimit().getLimit() > 0) {
            CreditAmountInfoVo.AmountInfo impRestAmountInfo = getAmountInfo(impRestLimit.getTotalLimit().getLimit(), impRestLimit.getTotalLimit().getAvailableLimit(), amountInfoConfig, amountInfoConfig.getImpRestConfig().getTitle(), amountInfoConfig.getImpRestConfig().getImageUrl());
            AccountResp accountLimit = accountService.getAccountLimit(uid, BizTypeCode.HB_IMPREST.name());
            if (accountLimit != null) {
                impRestAmountInfo.setDescribeInfoList(Lists.newArrayList(CreditAmountInfoVo.AmountInfo.DescriptionInfo.builder().describeInfo(amountInfoConfig.getImpRestConfig().getDescribeInfo() + DateUtil.convert2Str(accountLimit.getExpiredAt(), DateUtil.NYR)).build()));
            }
            amountInfoList.add(impRestAmountInfo);
        }

        List<CreditAmountInfoVo.DetailInfo> detailInfoList = Lists.newArrayList();

        //老版我的额度页使用明细
        DetailInfoConfig detailInfoConfig = configs.getDetailInfoConfig();
        //配置话术
        String respTip = StringUtils.isEmpty(detailInfoConfig.getRespTip()) ? "" : detailInfoConfig.getRespTip();
        Integer ctTempAmount = 0;
        Integer ctUsedAmount = LimitDetailResp.queryUsedLimit(cashLimit.getTotalLimit());
        List<AccountResp> accountResps = accountService.listAccountLimits(uid, Lists.newArrayList(BizTypeCode.CREDIT_TRANSACTION.name()));
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(accountResps)) {
            AccountResp accountResp = accountResps.get(0);
            ctTempAmount = LPUtils.nvl(accountResp.getTempLimit(),0);
            if (accountResp.getUsedLimit() != null) {
                ctUsedAmount = accountResp.getUsedLimit();
            }
        }

        //借现金账户使用明细,largeLoanAmountInfo:null不含中原消费账户,非null:含中原消费账户
        CreditAmountInfoVo.DetailInfo cashDetailInfo = getCashDetailInfo(uid, largeLoanAmountInfo, cashLimit.getTotalLimit().getLimit(), cashLimit.getTotalLimit().getAvailableLimit(), LimitDetailResp.queryUsedLimit(cashLimit.getTotalLimit()), detailInfoConfig, cashLimit.getLightLimit().getLimit());
        //代还账户使用明细，largeLoanAmountInfo:null不含中原消费账户,非null:含中原消费账户
        CreditAmountInfoVo.DetailInfo btDetailInfo = getBtDetailInfo(uid, largeLoanAmountInfo, btLimit.getTotalLimit().getLimit(), btLimit.getTotalLimit().getAvailableLimit(), LimitDetailResp.queryUsedLimit(btLimit.getTotalLimit()), detailInfoConfig, cashLimit.getLightLimit().getLimit());
        //白条账户使用明细
        CreditAmountInfoVo.DetailInfo ctDetailInfo = getCtDetailInfo(ctLimit.getTotalLimit().getLimit(), ctLimit.getTotalLimit().getAvailableLimit(), ctTempAmount, ctUsedAmount, detailInfoConfig);

        if (btLimit.getTotalLimit().getLimit() > 0) {
            detailInfoList.add(btDetailInfo);
        }
        if (ctLimit.getTotalLimit().getLimit() > 0) {
            detailInfoList.add(ctDetailInfo);
        }
        if (cashLimit.getTotalLimit().getLimit() > 0) {
            detailInfoList.add(cashDetailInfo);
        }

        if (isShowHugeLoan) {
            //大额贷账户使用明细，含中原消费账户
            CreditAmountInfoVo.DetailInfo hlDetailInfo = getHlDetailInfo(largeLoanAmountInfo, hugeLoanLimit, detailInfoConfig);
            if (hlDetailInfo != null) {
                detailInfoList.add(hlDetailInfo);
            }
        }

        //额度详情页
        CreditAmountInfoVo.AmountDetail btDetail = getBtDetail(
                largeLoanAmountInfo,
                btLimit.getHeavyLimit().getLimit(),
                btLimit.getHeavyLimit().getAvailableLimit(),
                btLimit.getLightLimit().getLimit(),
                btLimit.getLightLimit().getAvailableLimit(),
                amountInfoConfig);
        CreditAmountInfoVo.AmountDetail cashDetail = getCashDetail(
                largeLoanAmountInfo,
                cashLimit.getHeavyLimit().getLimit(),
                cashLimit.getHeavyLimit().getAvailableLimit(),
                cashLimit.getLightLimit().getLimit(),
                cashLimit.getLightLimit().getAvailableLimit(),
                amountInfoConfig);
        List<CreditAmountInfoVo.AmountDetail> amountDetailList = Lists.newArrayList(btDetail, cashDetail);

        //小微贷额度详情
        CreditAmountInfoVo.AmountDetail businessLoanDetail = null;
        if(isShowBusinessLoan && businessLoanSwitch == 0){
            businessLoanDetail = getDetail(
                    businessLoanLimit.getTotalLimit().getLimit(),
                    businessLoanLimit.getTotalLimit().getAvailableLimit(),
                    amountInfoConfig,
                    BusinessTypeEnum.BUSINESS_LOAN);
            if (null != businessLoanDetail){
                amountDetailList.add(businessLoanDetail);
            }
        }
        CreditAmountInfoVo.AmountDetail ctDetail = getCtDetail(
                ctLimit.getTotalLimit().getLimit(),
                ctLimit.getTotalLimit().getAvailableLimit(),
                amountInfoConfig);
        amountDetailList.add(ctDetail);

        if (isShowHugeLoan) {
            CreditAmountInfoVo.AmountDetail hlDetail = getHlDetail(largeLoanAmountInfo, hugeLoanLimit, amountInfoConfig);
            amountDetailList.add(hlDetail);
        }
        if (isShowEnjoyPay) {
            CreditAmountInfoVo.AmountDetail enjoyPayDetail = getDetail(
                    enjoyPayLimit.getTotalLimit().getLimit(),
                    enjoyPayLimit.getTotalLimit().getAvailableLimit(),
                    amountInfoConfig,
                    BusinessTypeEnum.ENJOY_PAY);
            amountDetailList.add(enjoyPayDetail);
        }

        if (isShowImpRest && impRestLimit.getTotalLimit().getLimit() > 0) {
            CreditAmountInfoVo.AmountDetail impRestDetail = getDetail(
                    impRestLimit.getTotalLimit().getLimit(),
                    impRestLimit.getTotalLimit().getAvailableLimit(),
                    amountInfoConfig,
                    BusinessTypeEnum.HB_IMPREST);
            amountDetailList.add(impRestDetail);
        }

        //功能位
        List<CreditAmountInfoVo.FunctionInfo> functionInfoList = getFunctionInfoList(uid);

        Integer totalAmount = limitDetailResp.getTotalLimit().getLimit();
        Integer availableAmount = limitDetailResp.getTotalLimit().getAvailableLimit();

        if (!isShowEnjoyPay) {
            totalAmount = totalAmount - (enjoyPayLimit.getTotalLimit().getLimit() == null ? 0 : enjoyPayLimit.getTotalLimit().getLimit());
            availableAmount = availableAmount - (enjoyPayLimit.getTotalLimit().getAvailableLimit() == null ? 0 : enjoyPayLimit.getTotalLimit().getAvailableLimit());
        }

        return CreditAmountInfoVo.builder()
                .availableAmount(availableAmount)
                .totalAmount(totalAmount)
                .amountInfoList(amountInfoList)
                .detailInfoList(detailInfoList)
                .functionInfoList(functionInfoList)
                .amountDetailList(amountDetailList)
                .respTip(respTip)
                .build();
    }

    private LargeLoanAmountInfo calcLargLoanAmountInfo(String uid) {
        LargeLoanAmountInfo largLoanAmountInfo = new LargeLoanAmountInfo();
        try {
            LargeLoanBank largeLoanBank = LargeLoanBank.builder().bank(BankEnum.ZYCFC.name()).assetId("ZYCFC_WF").build();
            LargeLoanChannelInfo largeLoanInfo = raiseCreditService.getUserCreditLimitForLargeLoan(uid, largeLoanBank);
            if (largeLoanInfo != null && "SUCCESS".equals(largeLoanInfo.getCreditStatus())) {
                largLoanAmountInfo.setHasLargeLoan(true);
                largLoanAmountInfo.setAccountType(largeLoanInfo.getAccountType());
                Integer availableLimitFromDocking = null;
                Integer availableLimitFromLoan = null;
                Integer creditLimitFromDocking = null;
                Integer creditLimitFromLoan = null;

                // 从 Docking 获取可用额度信息
                CreditAccountReq creditAccountReq = CreditAccountReq.builder()
                        .uid(uid)
                        .bank(BankEnum.ZYCFC.name())
                        .assetId("ZYCFC_WF")
                        .build();
                CreditAccountResp creditAccountResp = bankGatewayProxyService.getCreditAccountInfo(creditAccountReq);
                if (creditAccountResp != null) {
                    largLoanAmountInfo.setCreditEndDate(creditAccountResp.getCreditEndDate());
                    availableLimitFromDocking = creditAccountResp.getCanLendMaxAmount();
                    creditLimitFromDocking = creditAccountResp.getCreditLimit();
                } else {//防御性，取不到则认为没有
                    largLoanAmountInfo.setHasLargeLoan(false);
                }
                // 从 loan 获取可用额度信息
                List<AccountResp> accountResps = accountService.listAccountLimits(uid, Lists.newArrayList(largeLoanInfo.getAccountType().toString()));

                if (!org.apache.commons.collections4.CollectionUtils.isEmpty(accountResps)) {
                    availableLimitFromLoan = accountResps.get(0).getAvailableLimit();
                    creditLimitFromLoan = accountResps.get(0).getLimit();
                } else {//防御性，取不到则认为没有
                    largLoanAmountInfo.setHasLargeLoan(false);
                }

                // min (docking可用额度, loan可用额度)
                if (availableLimitFromLoan == null || availableLimitFromDocking == null) {
                    largLoanAmountInfo.setAvailableLimit(0);
                } else {
                    largLoanAmountInfo.setAvailableLimit(Math.max(Math.min(availableLimitFromLoan, availableLimitFromDocking), 0));
                }

                // min (docking授信额度, loan授信额度)
                if (creditLimitFromLoan == null || creditLimitFromDocking == null) {
                    largLoanAmountInfo.setCreditLimit(0);
                } else {
                    largLoanAmountInfo.setCreditLimit(Math.max(Math.min(creditLimitFromLoan, creditLimitFromDocking), 0));
                }
            }
        } catch (Exception e) {
            log.warn("获取中原无缝额度信息报错", e);
            largLoanAmountInfo.setHasLargeLoan(true);
            return largLoanAmountInfo;
        }

        return largLoanAmountInfo;
    }

    private CreditAmountInfoVo.AmountInfo getBtAmountInfo(String uid, LargeLoanAmountInfo largeLoanAmountInfo, Integer btTotalAmount, Integer btAvailableAmount, AmountInfoConfig amountInfoConfig, Integer ttCashTotalAmount) {
        CreditAmountInfoVo.AmountInfo btAmountInfo = CreditAmountInfoVo.AmountInfo.builder().build();
        btAmountInfo.setTitle(String.format(amountInfoConfig.getBtConfig().getTitle()));
        if (btTotalAmount > 0) {
            List<CreditAmountInfoVo.AmountInfo.DescriptionInfo> btAmountDescribeInfoList = Lists.newArrayList();
            Map<String, String> map = getZycfcDlDescribeInfo(uid, btTotalAmount, btAvailableAmount, amountInfoConfig.getBtConfig().getZycfcDlDescribeInfo(), amountInfoConfig.getBtConfig().getZycfcDlPopInfo());
            //有中原导流
            if (map != null && !CollectionUtils.isEmpty(map)) {
                CreditAmountInfoVo.AmountInfo.DescriptionInfo describeInfo = CreditAmountInfoVo.AmountInfo.DescriptionInfo.builder()
                        .popInfo(map.get("popInfo"))
                        .describeInfo(map.get("describeInfo"))
                        .build();
                btAmountDescribeInfoList.add(describeInfo);
            }
            if (largeLoanAmountInfo == null) {
                if (ttCashTotalAmount == 0) {
                    //老版本，不支持中原无缝作为轻资产大额贷
                    Map<String, String> wfMap = getZycfcWfDescribeInfo(uid, btTotalAmount, btAvailableAmount, amountInfoConfig.getCashConfig().getZycfcWfDescribeInfo(), amountInfoConfig.getCashConfig().getZycfcWfPopInfo());
                    //没有TT_CASH账户但是有中原无缝
                    if (wfMap != null && !CollectionUtils.isEmpty(wfMap)) {
                        CreditAmountInfoVo.AmountInfo.DescriptionInfo describeInfo = CreditAmountInfoVo.AmountInfo.DescriptionInfo.builder()
                                .popInfo(wfMap.get("popInfo"))
                                .describeInfo(wfMap.get("describeInfo"))
                                .build();
                        btAmountDescribeInfoList.add(describeInfo);
                    }
                }
            } else {
                //新版本，支持中原无缝作为轻资产大额贷
                //没有TT_CASH账户但是有中原无缝
                boolean isBtMinusLargeLoan = BusinessTypeEnum.TRAFFIC_TRANSFER.equals(largeLoanAmountInfo.getAccountType());
                if (isBtMinusLargeLoan) {
                    Integer wfTotalAmount = largeLoanAmountInfo.getCreditLimit();
                    Integer wfAvailableAmount = largeLoanAmountInfo.getAvailableLimit();
                    btTotalAmount = Math.max(btTotalAmount - wfTotalAmount, 0);
                    btAvailableAmount = Math.max(btAvailableAmount - wfAvailableAmount, 0);
                }
            }
            if (btTotalAmount > 0 && btAvailableAmount > 0) {
                btAmountInfo.setAmount(MoneyUtil.decimalFormatFromFen(btAvailableAmount));
                btAmountInfo.setDesp(amountInfoConfig.getCurrAvailableConfig() + MoneyUtil.decimalFormatFromFen(btAvailableAmount));
                btAmountInfo.setDescribeInfoList(btAmountDescribeInfoList);
            } else {
                btAmountInfo.setDesp(amountInfoConfig.getNoneAmountConfig());
            }
        } else {
            btAmountInfo.setDesp(amountInfoConfig.getNoneAmountConfig());
        }
        btAmountInfo.setImageUrl(amountInfoConfig.getBtConfig().getImageUrl());
        return btAmountInfo;
    }

    private Map<String, String> getZycfcDlDescribeInfo(String uid, Integer btTotalAmount, Integer btAvailableAmount, String describeInfo, String popInfo) {
        //中原导流消费额度
        Integer zycfcDlTotalAmount = 0;
        Integer zycfcDlAvailableAmount = 0;
        Date zycfcDlcreditEndDate = new Date();

        CreditAccountReq creditDlAccountReq = CreditAccountReq.builder()
                .uid(uid)
                .bank(BankEnum.ZYCFC.toString())
                .assetId("ZYCFC_DL")
                .build();
        CreditAccountResp creditDlAccountResp = null;
        try {
            creditDlAccountResp = bankGatewayProxyService.getCreditAccountInfo(creditDlAccountReq);
        } catch (Exception e) {
            log.warn("获取中原导流账户异常,uid=" + uid, e);
        }
        boolean hasZycfcDlAccount = false;
        if (null != creditDlAccountResp && null != creditDlAccountResp.getCreditLimit()) {
            if (null != creditDlAccountResp.getCreditEndDate()) {
                hasZycfcDlAccount = true;
            }
            zycfcDlTotalAmount = creditDlAccountResp.getCreditLimit();
            zycfcDlAvailableAmount = creditDlAccountResp.getAvailableLimit();
            zycfcDlcreditEndDate = creditDlAccountResp.getCreditEndDate();
        }
        if (hasZycfcDlAccount) {
            //中原导流账户
            String dlTotalAmountStr = MoneyUtil.decimalFormatFromFen(Math.min(zycfcDlTotalAmount, btTotalAmount));
            String dlCreditEndDateStr = DateUtil.convert2Str(zycfcDlcreditEndDate, "yyyy.MM.dd");
            String dlAvailableStr = MoneyUtil.decimalFormatFromFen(Math.min(zycfcDlAvailableAmount, btAvailableAmount) > 0 ? Math.min(zycfcDlAvailableAmount, btAvailableAmount) : 0);

            Map<String, String> map = Maps.newHashMap();
            map.put("describeInfo", String.format(describeInfo, dlTotalAmountStr));
            map.put("popInfo", String.format(popInfo, dlTotalAmountStr, dlCreditEndDateStr, dlAvailableStr));
            return map;
        }
        return null;
    }

    private Map<String, String> getZycfcWfDescribeInfo(String uid, Integer btTotalAmount, Integer btAvailableAmount, String describeInfo, String popInfo) {
        //中原无缝消费额度
        Integer zycfcWfTotalAmount = 0;
        Integer zycfcWfAvailableAmount = 0;
        Date zycfcWfcreditEndDate = new Date();
        CreditAccountReq creditWfAccountReq = CreditAccountReq.builder()
                .uid(uid)
                .bank(BankEnum.ZYCFC.toString())
                .assetId("ZYCFC_WF")
                .build();
        CreditAccountResp creditWfAccountResp = null;
        try {
            creditWfAccountResp = bankGatewayProxyService.getCreditAccountInfo(creditWfAccountReq);
        } catch (Exception e) {
            log.warn("获取中原无缝账户异常,uid=" + uid, e);
        }
        boolean hasZycfcWfAccount = false;
        if (null != creditWfAccountResp && null != creditWfAccountResp.getCreditLimit()) {
            zycfcWfTotalAmount = creditWfAccountResp.getCreditLimit();
            zycfcWfAvailableAmount = creditWfAccountResp.getAvailableLimit();
            zycfcWfcreditEndDate = creditWfAccountResp.getCreditEndDate();
            if (null != creditWfAccountResp.getCreditEndDate()) {
                hasZycfcWfAccount = true;
            }
        }
        if (hasZycfcWfAccount) {
            //中原无缝账户
            String wfTotalAmountStr = MoneyUtil.decimalFormatFromFen(Math.min(zycfcWfTotalAmount, btTotalAmount));
            String wfCreditEndDateStr = DateUtil.convert2Str(zycfcWfcreditEndDate, "yyyy.MM.dd");
            String wfAvailableStr = MoneyUtil.decimalFormatFromFen(Math.min(zycfcWfAvailableAmount, btAvailableAmount) > 0 ? Math.min(zycfcWfAvailableAmount, btAvailableAmount) : 0);

            Map<String, String> map = Maps.newHashMap();
            map.put("describeInfo", String.format(describeInfo, wfTotalAmountStr));
            map.put("popInfo", String.format(popInfo, wfTotalAmountStr, wfCreditEndDateStr, wfAvailableStr));
            return map;

        }
        return null;
    }

    private CreditAmountInfoVo.AmountInfo getCashAmountInfo(String uid, LargeLoanAmountInfo largeLoanAmountInfo, Integer cashTotalAmount, Integer cashAvailableAmount, AmountInfoConfig amountInfoConfig, Integer ttCashTotalAmount) {
        CreditAmountInfoVo.AmountInfo cashAmountInfo = CreditAmountInfoVo.AmountInfo.builder().build();
        cashAmountInfo.setTitle(String.format(amountInfoConfig.getCashConfig().getTitle()));
        if (cashTotalAmount > 0) {
            List<CreditAmountInfoVo.AmountInfo.DescriptionInfo> cashDescribeInfoList = Lists.newArrayList();
            if (largeLoanAmountInfo == null) {
                if (ttCashTotalAmount > 0) {
                    //老版本，不拆分中原无缝作为大额贷的轻资产
                    Map<String, String> map = getZycfcWfDescribeInfo(uid, cashTotalAmount, cashAvailableAmount, amountInfoConfig.getCashConfig().getZycfcWfDescribeInfo(), amountInfoConfig.getCashConfig().getZycfcWfPopInfo());
                    //有中原无缝
                    if (map != null && !CollectionUtils.isEmpty(map)) {
                        CreditAmountInfoVo.AmountInfo.DescriptionInfo describeInfo = CreditAmountInfoVo.AmountInfo.DescriptionInfo.builder()
                                .popInfo(map.get("popInfo"))
                                .describeInfo(map.get("describeInfo"))
                                .build();
                        cashDescribeInfoList.add(describeInfo);
                    }
                }
            } else {
                //新版本，拆分中原无缝作为大额贷的轻资产
                boolean isCashMinusLargeLoan = BusinessTypeEnum.TT_CASH.equals(largeLoanAmountInfo.getAccountType());
                if (isCashMinusLargeLoan) {
                    Integer wfTotalAmount = largeLoanAmountInfo.getCreditLimit();
                    Integer wfAvailableAmount = largeLoanAmountInfo.getAvailableLimit();
                    cashTotalAmount = Math.max(cashTotalAmount - wfTotalAmount, 0);
                    cashAvailableAmount = Math.max(cashAvailableAmount - wfAvailableAmount, 0);
                }
            }
            if (cashTotalAmount > 0) {
                cashAmountInfo.setAmount(MoneyUtil.decimalFormatFromFen(cashAvailableAmount));
                cashAmountInfo.setDesp(amountInfoConfig.getCurrAvailableConfig() + MoneyUtil.decimalFormatFromFen(cashAvailableAmount));
                cashAmountInfo.setDescribeInfoList(cashDescribeInfoList);
            } else {
                cashAmountInfo.setDesp(amountInfoConfig.getNoneAmountConfig());
            }
        } else {
            cashAmountInfo.setDesp(amountInfoConfig.getNoneAmountConfig());
        }
        cashAmountInfo.setImageUrl(amountInfoConfig.getCashConfig().getImageUrl());
        return cashAmountInfo;
    }

    private CreditAmountInfoVo.AmountInfo getAmountInfo(Integer totalAmount, Integer availableAmount, AmountInfoConfig amountInfoConfig, String title, String imageUrl) {
        CreditAmountInfoVo.AmountInfo amountInfo = CreditAmountInfoVo.AmountInfo.builder().build();
        amountInfo.setTitle(String.format(title));
        if (totalAmount > 0) {
            amountInfo.setAmount(MoneyUtil.decimalFormatFromFen(availableAmount));
            amountInfo.setDesp(amountInfoConfig.getCurrAvailableConfig() + MoneyUtil.decimalFormatFromFen(availableAmount));
        } else {
            amountInfo.setDesp(amountInfoConfig.getNoneAmountConfig());
        }
        amountInfo.setImageUrl(imageUrl);
        return amountInfo;
    }

    private CreditAmountInfoVo.AmountInfo getHlAmountInfo(LargeLoanAmountInfo largeLoanAmountInfo, BizTypeLimit hugeLoanLimit, AmountInfoConfig amountInfoConfig) {
        CreditAmountInfoVo.AmountInfo amountInfo = CreditAmountInfoVo.AmountInfo.builder().build();
        Integer totalAmount = 0;
        Integer availableAmount = 0;
        if (largeLoanAmountInfo.isHasLargeLoan() && largeLoanAmountInfo.getCreditLimit() > 0) {
            totalAmount = largeLoanAmountInfo.getCreditLimit();
            availableAmount = largeLoanAmountInfo.getAvailableLimit();

            String wfTotalAmountStr = MoneyUtil.decimalFormatFromFen(totalAmount);
            String wfAvailableStr = MoneyUtil.decimalFormatFromFen(availableAmount);
            CreditAmountInfoVo.AmountInfo.DescriptionInfo describleInfo = CreditAmountInfoVo.AmountInfo.DescriptionInfo.builder()
                    .describeInfo(amountInfoConfig.getHlConfig().getZycfcWfDescribeInfo()).build();
            if (largeLoanAmountInfo.getCreditEndDate() != null) {
                String wfCreditEndDateStr = DateUtil.convert2Str(largeLoanAmountInfo.getCreditEndDate(), "yyyy.MM.dd");
                describleInfo.setPopInfo(String.format(amountInfoConfig.getHlConfig().getZycfcWfPopInfo(), wfTotalAmountStr, wfCreditEndDateStr, wfAvailableStr));
            } else {
                describleInfo.setPopInfo(String.format(amountInfoConfig.getHlConfig().getZycfcWfPopNoDateInfo(), wfTotalAmountStr, wfAvailableStr));
            }
            List<CreditAmountInfoVo.AmountInfo.DescriptionInfo> describeInfoList = Lists.newArrayList(describleInfo);
            amountInfo.setDescribeInfoList(describeInfoList);
        } else {
            if (configs.getHugeLoanSelected() == 1) {
                if (hugeLoanLimit != null && hugeLoanLimit.getTotalLimit() != null) {
                    LimitComponent limitComponent = hugeLoanLimit.getTotalLimit();
                    if (limitComponent.getLimit() != null && limitComponent.getLimit() > 0) {
                        totalAmount = hugeLoanLimit.getTotalLimit().getLimit();
                        availableAmount = hugeLoanLimit.getTotalLimit().getAvailableLimit();
                    }
                }
            }
        }
        if (totalAmount > 0 && availableAmount > 0) {
            amountInfo.setAmount(MoneyUtil.decimalFormatFromFen(availableAmount));
            amountInfo.setDesp(amountInfoConfig.getCurrAvailableConfig() + MoneyUtil.decimalFormatFromFen(availableAmount));
        } else {
            amountInfo.setDesp(amountInfoConfig.getNoneAmountConfig());
        }
        amountInfo.setTitle(String.format(amountInfoConfig.getHlConfig().getTitle()));
        amountInfo.setImageUrl(amountInfoConfig.getHlConfig().getImageUrl());
        return amountInfo;
    }

    private CreditAmountInfoVo.DetailInfo getCashDetailInfo(String uid, LargeLoanAmountInfo largeLoanAmountInfo, Integer cashTotalAmount, Integer cashAvailableAmount, Integer cashUsedAmount, DetailInfoConfig detailInfoConfig, Integer ttCashTotalAmount) {
        CreditAmountInfoVo.DetailInfo.DescriptionInfo describeInfo = null;
        if (ttCashTotalAmount > 0) {
            if (largeLoanAmountInfo == null) {
                //老版本
                Map<String, String> map = getZycfcWfDescribeInfo(uid, cashTotalAmount, cashAvailableAmount, detailInfoConfig.getCashConfig().getZycfcWfDescribeInfo(), detailInfoConfig.getCashConfig().getZycfcWfPopInfo());
                //有中原无缝
                if (map != null && !CollectionUtils.isEmpty(map)) {
                    describeInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder()
                            .popInfo(map.get("popInfo"))
                            .describeInfo(map.get("describeInfo"))
                            .build();
                }
            } else {
                //新版本，支持中原无缝作为轻资产大额贷
                boolean isCashMinusLargeLoan = BusinessTypeEnum.TT_CASH.equals(largeLoanAmountInfo.getAccountType());
                if (isCashMinusLargeLoan) {
                    Integer wfTotalAmount = largeLoanAmountInfo.getCreditLimit();
                    Integer wfAvailableAmount = largeLoanAmountInfo.getAvailableLimit();
                    cashTotalAmount = Math.max(cashTotalAmount - wfTotalAmount, 0);
                    cashAvailableAmount = Math.max(cashAvailableAmount - wfAvailableAmount, 0);
                    cashUsedAmount = cashUsedAmount - wfTotalAmount + wfAvailableAmount;
                }
            }
        }

        CreditAmountInfoVo.DetailInfo.DescriptionInfo cashDetailDescribeInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder()
                .describeInfo(String.format(detailInfoConfig.getBtConfig().getDescribeInfo(), MoneyUtil.decimalFormatFromFen(cashUsedAmount), MoneyUtil.decimalFormatFromFen(cashAvailableAmount)))
                .build();
        List<CreditAmountInfoVo.DetailInfo.DescriptionInfo> cashDetailDescribeInfoList = Lists.newArrayList(cashDetailDescribeInfo);
        if (describeInfo != null) {
            cashDetailDescribeInfoList.add(describeInfo);
        }
        CreditAmountInfoVo.DetailInfo cashDetailInfo = CreditAmountInfoVo.DetailInfo.builder()
                .title(String.format(detailInfoConfig.getCashConfig().getTitle(), MoneyUtil.decimalFormatFromFen(cashTotalAmount)))
                .describeInfoList(cashDetailDescribeInfoList)
                .build();
        return cashDetailInfo;
    }

    private CreditAmountInfoVo.DetailInfo getBtDetailInfo(String uid, LargeLoanAmountInfo largeLoanAmountInfo, Integer btTotalAmount, Integer btAvailableAmount, Integer btUsedAmount, DetailInfoConfig detailInfoConfig, Integer ttCashTotalAmount) {
        CreditAmountInfoVo.DetailInfo.DescriptionInfo dlDescribeInfo = null;
        CreditAmountInfoVo.DetailInfo.DescriptionInfo wfDescribeInfo = null;
        Map<String, String> map = getZycfcDlDescribeInfo(uid, btTotalAmount, btAvailableAmount, detailInfoConfig.getBtConfig().getZycfcDlDescribeInfo(), detailInfoConfig.getBtConfig().getZycfcDlPopInfo());
        //有中原导流
        if (map != null && !CollectionUtils.isEmpty(map)) {
            dlDescribeInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder()
                    .popInfo(map.get("popInfo"))
                    .describeInfo(map.get("describeInfo"))
                    .build();
        }
        if (largeLoanAmountInfo == null) {
            if (ttCashTotalAmount == 0) {
                Map<String, String> wfMap = getZycfcWfDescribeInfo(uid, btTotalAmount, btAvailableAmount, detailInfoConfig.getCashConfig().getZycfcWfDescribeInfo(), detailInfoConfig.getCashConfig().getZycfcWfPopInfo());
                //有中原无缝
                if (wfMap != null && !CollectionUtils.isEmpty(wfMap)) {
                    wfDescribeInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder()
                            .popInfo(wfMap.get("popInfo"))
                            .describeInfo(wfMap.get("describeInfo"))
                            .build();
                }
            }
        } else {
            boolean isBtMinusLargeLoan = BusinessTypeEnum.TRAFFIC_TRANSFER.equals(largeLoanAmountInfo.getAccountType());
            if (isBtMinusLargeLoan) {
                //新版本，支持中原无缝作为轻资产大额贷
                Integer wfTotalAmount = largeLoanAmountInfo.getCreditLimit();
                Integer wfAvailableAmount = largeLoanAmountInfo.getAvailableLimit();
                btTotalAmount = Math.max(btTotalAmount - wfTotalAmount, 0);
                btAvailableAmount = Math.max(btAvailableAmount - wfAvailableAmount, 0);
                btUsedAmount = btUsedAmount - wfTotalAmount + wfAvailableAmount;
            }
        }
        CreditAmountInfoVo.DetailInfo.DescriptionInfo btDetailDescribeInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder()
                .describeInfo(String.format(detailInfoConfig.getBtConfig().getDescribeInfo(), MoneyUtil.decimalFormatFromFen(btUsedAmount), MoneyUtil.decimalFormatFromFen(btAvailableAmount)))
                .build();
        List<CreditAmountInfoVo.DetailInfo.DescriptionInfo> btDetailDescribeInfoList = Lists.newArrayList(btDetailDescribeInfo);
        if (dlDescribeInfo != null) {
            btDetailDescribeInfoList.add(dlDescribeInfo);
        }
        if (wfDescribeInfo != null) {
            btDetailDescribeInfoList.add(wfDescribeInfo);
        }
        CreditAmountInfoVo.DetailInfo btDetailInfo = CreditAmountInfoVo.DetailInfo.builder()
                .title(String.format(detailInfoConfig.getBtConfig().getTitle(), MoneyUtil.decimalFormatFromFen(btTotalAmount)))
                .describeInfoList(btDetailDescribeInfoList)
                .build();
        return btDetailInfo;
    }

    private CreditAmountInfoVo.DetailInfo getCtDetailInfo(Integer ctTotalAmount, Integer ctAvailableAmount, Integer ctTempAmount, Integer ctUsedAmount, DetailInfoConfig detailInfoConfig) {
        CreditAmountInfoVo.DetailInfo ctDetailInfo = CreditAmountInfoVo.DetailInfo.builder().build();
        List<CreditAmountInfoVo.DetailInfo.DescriptionInfo> ctDescribeInfoList = Lists.newArrayList();
        if (ctTotalAmount > 0) {
            CreditAmountInfoVo.DetailInfo.DescriptionInfo ctDescribeInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder()
                    .describeInfo(String.format(detailInfoConfig.getCtConfig().getDescribeInfo(), MoneyUtil.decimalFormatFromFen(ctUsedAmount), MoneyUtil.decimalFormatFromFen(ctAvailableAmount))).build();
            ctDescribeInfoList.add(ctDescribeInfo);
            CreditAmountInfoVo.DetailInfo.DescriptionInfo ctTempLimitInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder().build();
            if (ctTempAmount > 0) {
                ctTempLimitInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder()
                        .describeInfo(String.format(detailInfoConfig.getCtConfig().getTempLimitInfo(), MoneyUtil.decimalFormatFromFen(ctTempAmount))).build();
            }

            if (ctTempAmount > 0) {
                ctDescribeInfoList.add(ctTempLimitInfo);
            }
            ctDetailInfo = CreditAmountInfoVo.DetailInfo.builder()
                    .title(String.format(detailInfoConfig.getCtConfig().getTitle(), MoneyUtil.decimalFormatFromFen(ctTotalAmount)))
                    .describeInfoList(ctDescribeInfoList)
                    .build();
        }
        return ctDetailInfo;
    }

    private CreditAmountInfoVo.DetailInfo getHlDetailInfo(LargeLoanAmountInfo largeLoanAmountInfo, BizTypeLimit hugeLoanLimit, DetailInfoConfig detailInfoConfig) {
        CreditAmountInfoVo.DetailInfo.DescriptionInfo wfDescribeInfo = null;
        Integer availableAmount = 0;
        Integer totalAmount = 0;
        if (largeLoanAmountInfo.isHasLargeLoan() && largeLoanAmountInfo.getCreditLimit() > 0) {
            availableAmount = largeLoanAmountInfo.getAvailableLimit();
            totalAmount = largeLoanAmountInfo.getCreditLimit();

            String wfTotalAmountStr = MoneyUtil.decimalFormatFromFen(totalAmount);
            String wfAvailableStr = MoneyUtil.decimalFormatFromFen(availableAmount);
            wfDescribeInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder().describeInfo(String.format(detailInfoConfig.getHlConfig().getZycfcWfDescribeInfo(), wfTotalAmountStr)).build();
            if (largeLoanAmountInfo.getCreditEndDate() != null) {
                String wfCreditEndDateStr = DateUtil.convert2Str(largeLoanAmountInfo.getCreditEndDate(), "yyyy.MM.dd");
                wfDescribeInfo.setPopInfo(String.format(detailInfoConfig.getHlConfig().getZycfcWfPopInfo(), wfTotalAmountStr, wfCreditEndDateStr, wfAvailableStr));
            } else {
                wfDescribeInfo.setPopInfo(String.format(detailInfoConfig.getHlConfig().getZycfcWfPopNoDateInfo(), wfTotalAmountStr, wfAvailableStr));
            }
        } else {
            if (configs.getHugeLoanSelected() == 1) {
                if (hugeLoanLimit != null && hugeLoanLimit.getTotalLimit() != null) {
                    LimitComponent limitComponent = hugeLoanLimit.getTotalLimit();
                    if (limitComponent.getLimit() != null && limitComponent.getLimit() > 0) {
                        totalAmount = hugeLoanLimit.getTotalLimit().getLimit();
                        availableAmount = hugeLoanLimit.getTotalLimit().getAvailableLimit();
                    }
                }
            }
        }

        if (totalAmount == 0) {
            return null;
        }
        Integer hlUsedAmount = totalAmount - availableAmount;
        CreditAmountInfoVo.DetailInfo.DescriptionInfo hlDetailDescribeInfo = CreditAmountInfoVo.DetailInfo.DescriptionInfo.builder()
                .describeInfo(String.format(detailInfoConfig.getHlConfig().getDescribeInfo(), MoneyUtil.decimalFormatFromFen(hlUsedAmount), MoneyUtil.decimalFormatFromFen(availableAmount)))
                .build();
        List<CreditAmountInfoVo.DetailInfo.DescriptionInfo> hlDetailDescribeInfoList = Lists.newArrayList(hlDetailDescribeInfo);

        if (wfDescribeInfo != null) {
            hlDetailDescribeInfoList.add(wfDescribeInfo);
        }
        CreditAmountInfoVo.DetailInfo hlDetailInfo = CreditAmountInfoVo.DetailInfo.builder()
                .title(String.format(detailInfoConfig.getHlConfig().getTitle(), MoneyUtil.decimalFormatFromFen(totalAmount)))
                .describeInfoList(hlDetailDescribeInfoList)
                .build();
        return hlDetailInfo;
    }

    private CreditAmountInfoVo.AmountDetail getBtDetail(LargeLoanAmountInfo largeLoanAmountInfo, Integer btTotalAmount, Integer btAvailableAmount,
                                                        Integer ttTotalAmount, Integer ttAvailableAmount, AmountInfoConfig amountInfoConfig) {
        CreditAmountInfoVo.AmountDetail btDetail = CreditAmountInfoVo.AmountDetail.builder().title(amountInfoConfig.getBtConfig().getTitle()).build();
        if (btTotalAmount > 0 || ttTotalAmount > 0) {
            List<CreditAmountInfoVo.AmountDetail.Detail> details = Lists.newArrayList();
            if (btTotalAmount > 0) {
                details.add(CreditAmountInfoVo.AmountDetail.Detail.builder()
                        .totalAmount(btTotalAmount)
                        .availableAmount(btAvailableAmount)
                        .title(amountInfoConfig.getCommonAmountConfig())
                        .describeInfo(amountInfoConfig.getDetailTip()
                                .replace("#curr", MoneyUtil.decimalFormatFromFen(btAvailableAmount))
                                .replace("#total", MoneyUtil.decimalFormatFromFen(btTotalAmount)))
                        .build());
            }
            if (ttTotalAmount > 0) {
                if (largeLoanAmountInfo != null && largeLoanAmountInfo.getAccountType() != null && BusinessTypeEnum.TRAFFIC_TRANSFER.equals(largeLoanAmountInfo.getAccountType())) {
                    Integer wfAvailableAmount = largeLoanAmountInfo.getAvailableLimit();
                    Integer wfTotalAmount = largeLoanAmountInfo.getCreditLimit();
                    ttTotalAmount = Math.max(ttTotalAmount - wfTotalAmount, 0);
                    ttAvailableAmount = Math.max(ttAvailableAmount - wfAvailableAmount, 0);
                }
                if (ttTotalAmount > 0) {
                    details.add(CreditAmountInfoVo.AmountDetail.Detail.builder()
                            .totalAmount(ttTotalAmount)
                            .availableAmount(ttAvailableAmount)
                            .title(amountInfoConfig.getSpecialAmountConfig())
                            .describeInfo(amountInfoConfig.getDetailTip()
                                    .replace("#curr", MoneyUtil.decimalFormatFromFen(ttAvailableAmount))
                                    .replace("#total", MoneyUtil.decimalFormatFromFen(ttTotalAmount)))
                            .build());
                }
            }
            if (btAvailableAmount == 0 && ttAvailableAmount == 0) {
                btDetail.setDesp(amountInfoConfig.getNoneAmountConfig());
            } else {
                btDetail.setDetailList(details);
            }
        } else {
            btDetail.setDesp(amountInfoConfig.getYetOpenedConfig());
        }
        return btDetail;
    }


    private CreditAmountInfoVo.AmountDetail getCashDetail(LargeLoanAmountInfo largeLoanAmountInfo, Integer cashTotalAmount, Integer cashAvailableAmount,
                                                          Integer ttCashTotalAmount, Integer ttCashAvailableAmount, AmountInfoConfig amountInfoConfig) {
        CreditAmountInfoVo.AmountDetail cashDetail = CreditAmountInfoVo.AmountDetail.builder().title(amountInfoConfig.getCashConfig().getTitle()).build();
        List<CreditAmountInfoVo.AmountDetail.Detail> detailList = Lists.newArrayList();
        if (cashTotalAmount > 0 || ttCashTotalAmount > 0) {
            if (cashTotalAmount > 0) {
                CreditAmountInfoVo.AmountDetail.Detail detail = CreditAmountInfoVo.AmountDetail.Detail.builder()
                        .totalAmount(cashTotalAmount)
                        .availableAmount(cashAvailableAmount)
                        .title(amountInfoConfig.getCommonAmountConfig())
                        .describeInfo(amountInfoConfig.getDetailTip()
                                .replace("#curr", MoneyUtil.decimalFormatFromFen(cashAvailableAmount))
                                .replace("#total", MoneyUtil.decimalFormatFromFen(cashTotalAmount)))
                        .build();
                detailList.add(detail);
            }
            if (ttCashTotalAmount > 0) {
                if (largeLoanAmountInfo != null && largeLoanAmountInfo.getAccountType() != null && BusinessTypeEnum.TT_CASH.equals(largeLoanAmountInfo.getAccountType())) {
                    Integer wfAvailableAmount = largeLoanAmountInfo.getAvailableLimit();
                    Integer wfTotalAmount = largeLoanAmountInfo.getCreditLimit();
                    ttCashTotalAmount = Math.max(ttCashTotalAmount - wfTotalAmount, 0);
                    ttCashAvailableAmount = Math.max(ttCashAvailableAmount - wfAvailableAmount, 0);
                }
                if (ttCashTotalAmount > 0) {
                    CreditAmountInfoVo.AmountDetail.Detail detail = CreditAmountInfoVo.AmountDetail.Detail.builder()
                            .totalAmount(ttCashTotalAmount)
                            .availableAmount(ttCashAvailableAmount)
                            .title(amountInfoConfig.getSpecialAmountConfig())
                            .describeInfo(amountInfoConfig.getDetailTip()
                                    .replace("#curr", MoneyUtil.decimalFormatFromFen(ttCashAvailableAmount))
                                    .replace("#total", MoneyUtil.decimalFormatFromFen(ttCashTotalAmount)))
                            .build();
                    detailList.add(detail);
                }
            }
            if (cashAvailableAmount == 0 && ttCashAvailableAmount == 0) {
                cashDetail.setDesp(amountInfoConfig.getNoneAmountConfig());
            } else {
                cashDetail.setDetailList(detailList);
            }
        } else {
            cashDetail.setDesp(amountInfoConfig.getYetOpenedConfig());
        }
        return cashDetail;
    }

    private CreditAmountInfoVo.AmountDetail getDetail(Integer totalAmount, Integer availableAmount, AmountInfoConfig amountInfoConfig, BusinessTypeEnum businessTypeEnum) {

        CreditAmountInfoVo.AmountDetail detail = CreditAmountInfoVo.AmountDetail.builder().build();

        if (BusinessTypeEnum.HUGE_LOAN.equals(businessTypeEnum)) {
            detail.setTitle(amountInfoConfig.getHlConfig().getTitle());
        } else if (BusinessTypeEnum.ENJOY_PAY.equals(businessTypeEnum)) {
            detail.setTitle(amountInfoConfig.getEnjoyPayConfig().getTitle());
        } else if(BusinessTypeEnum.BUSINESS_LOAN.equals(businessTypeEnum)){
            detail.setTitle(amountInfoConfig.getBusinessLoanConfig().getTitle());
        } else if(BusinessTypeEnum.HB_IMPREST.equals(businessTypeEnum)){
            detail.setTitle(amountInfoConfig.getImpRestConfig().getTitle());
        }

        List<CreditAmountInfoVo.AmountDetail.Detail> details = Lists.newArrayList();

        if (totalAmount > 0) {
            details.add(CreditAmountInfoVo.AmountDetail.Detail.builder()
                    .totalAmount(totalAmount)
                    .availableAmount(availableAmount)
                    .title(amountInfoConfig.getCommonAmountConfig())
                    .describeInfo(amountInfoConfig.getDetailTip()
                            .replace("#curr", MoneyUtil.decimalFormatFromFen(availableAmount))
                            .replace("#total", MoneyUtil.decimalFormatFromFen(totalAmount)))
                    .build());
        } else {
            detail.setDesp(amountInfoConfig.getYetOpenedConfig());
        }

        detail.setDetailList(details);
        return detail;
    }

    /**
     * 账户额度与customer额度取小逻辑已被LendEngine实现，此处不必再次取小
     *
     * @param ctTotalAmount
     * @param ctAvailableAmount
     * @param amountInfoConfig
     * @return
     */
    private CreditAmountInfoVo.AmountDetail getCtDetail(Integer ctTotalAmount, Integer ctAvailableAmount, AmountInfoConfig amountInfoConfig) {
        CreditAmountInfoVo.AmountDetail ctDetail = CreditAmountInfoVo.AmountDetail.builder()
                .title(lpFunctions.changeCtTitle(amountInfoConfig.getCtConfig().getTitle(), false)).build();
        List<CreditAmountInfoVo.AmountDetail.Detail> details = Lists.newArrayList();
        if (ctTotalAmount > 0) {
            details.add(CreditAmountInfoVo.AmountDetail.Detail.builder()
                    .totalAmount(ctTotalAmount)
                    .availableAmount(ctAvailableAmount)
                    .title(amountInfoConfig.getCommonAmountConfig())
                    .describeInfo(amountInfoConfig.getDetailTip()
                            .replace("#curr", MoneyUtil.decimalFormatFromFen(ctAvailableAmount))
                            .replace("#total", MoneyUtil.decimalFormatFromFen(ctTotalAmount)))
                    .build());
        } else {
            ctDetail.setDesp(amountInfoConfig.getYetOpenedConfig());
        }

        ctDetail.setDetailList(details);
        return ctDetail;
    }


    /**
     * @param largeLoanAmountInfo
     * @param hugeLoanLimit
     * @param amountInfoConfig
     * @return
     */
    private CreditAmountInfoVo.AmountDetail getHlDetail(LargeLoanAmountInfo largeLoanAmountInfo, BizTypeLimit hugeLoanLimit, AmountInfoConfig amountInfoConfig) {
        CreditAmountInfoVo.AmountDetail hlDetail = CreditAmountInfoVo.AmountDetail.builder().title(amountInfoConfig.getHlConfig().getTitle()).build();
        List<CreditAmountInfoVo.AmountDetail.Detail> details = Lists.newArrayList();
        Integer hlAvailableAmount = 0;
        Integer hlTotalAmount = 0;
        Integer wfAvailableAmount = 0;
        Integer wfTotalAmount = 0;
        if (largeLoanAmountInfo != null && largeLoanAmountInfo.getCreditLimit() > 0) {
            wfAvailableAmount = largeLoanAmountInfo.getAvailableLimit();
            wfTotalAmount = largeLoanAmountInfo.getCreditLimit();
        } else {
            if (configs.getHugeLoanSelected() == 1) {
                if (hugeLoanLimit != null && hugeLoanLimit.getTotalLimit() != null) {
                    LimitComponent limitComponent = hugeLoanLimit.getTotalLimit();
                    if (limitComponent.getLimit() != null && limitComponent.getLimit() > 0) {
                        hlTotalAmount = hugeLoanLimit.getTotalLimit().getLimit();
                        hlAvailableAmount = hugeLoanLimit.getTotalLimit().getAvailableLimit() != null ? hugeLoanLimit.getTotalLimit().getAvailableLimit() : 0;
                    }
                }
            }
        }
        if(wfTotalAmount > 0||hlTotalAmount > 0) {
            if (wfTotalAmount > 0 && wfAvailableAmount > 0) {
                details.add(CreditAmountInfoVo.AmountDetail.Detail.builder()
                        .totalAmount(wfTotalAmount)
                        .availableAmount(wfAvailableAmount)
                        .title(amountInfoConfig.getSpecialAmountConfig())
                        .describeInfo(amountInfoConfig.getDetailTip()
                                .replace("#curr", MoneyUtil.decimalFormatFromFen(wfAvailableAmount))
                                .replace("#total", MoneyUtil.decimalFormatFromFen(wfTotalAmount)))
                        .build());
            }
            if (hlTotalAmount > 0 && hlAvailableAmount > 0) {
                details.add(CreditAmountInfoVo.AmountDetail.Detail.builder()
                        .totalAmount(hlTotalAmount)
                        .availableAmount(hlAvailableAmount)
                        .title(amountInfoConfig.getCommonAmountConfig())
                        .describeInfo(amountInfoConfig.getDetailTip()
                                .replace("#curr", MoneyUtil.decimalFormatFromFen(hlAvailableAmount))
                                .replace("#total", MoneyUtil.decimalFormatFromFen(hlTotalAmount)))
                        .build());
            }
            if(wfAvailableAmount == 0 && hlAvailableAmount == 0) {
                hlDetail.setDesp(amountInfoConfig.getNoneAmountConfig());
            }else{
                hlDetail.setDetailList(details);
            }
        }else{
            hlDetail.setDesp(amountInfoConfig.getYetOpenedConfig());
        }
        return hlDetail;
    }

    private List<CreditAmountInfoVo.FunctionInfo> getFunctionInfoList(String uid) {
        List<CreditAmountInfoVo.FunctionInfo> functionInfoList = Lists.newArrayList();
        boolean canAddLimit = raiseCreditService.canAddLimit(uid);
        FunctionInfoConfig functionInfoConfig = configs.getFunctionInfoConfig();
        //提额功能位
        functionInfoList.add(CreditAmountInfoVo.FunctionInfo.builder()
                .title(functionInfoConfig.getRaiseCreditConfig().getTitle())
                .status(canAddLimit ? functionInfoConfig.getRaiseCreditConfig().getCanRaiseCreditStatus() :
                        functionInfoConfig.getRaiseCreditConfig().getCanNotRaiseCreditStatus())
                .available(canAddLimit)
                .jumpUrl(functionInfoConfig.getRaiseCreditConfig().getJumpUrl())
                .logoUrl(functionInfoConfig.getRaiseCreditConfig().getLogoUrl())
                .build());
        //还呗待还功能位
        String hbPendRepayStatus = "订单获取失败";
        try {
            hbPendRepayStatus = getHbPendRepayStatus(uid, functionInfoConfig);
        } catch (Exception e) {
            log.error("订单获取失败, uid: " + uid, e);
        }
        functionInfoList.add(CreditAmountInfoVo.FunctionInfo.builder()
                .title(functionInfoConfig.getHbPendRepayConfig().getTitle())
                .status(hbPendRepayStatus)
                .available(true)
                .jumpUrl(functionInfoConfig.getHbPendRepayConfig().getJumpUrl())
                .logoUrl(functionInfoConfig.getHbPendRepayConfig().getLogoUrl())
                .build());
        //借还记录功能位
        functionInfoList.add(CreditAmountInfoVo.FunctionInfo.builder()
                .title(functionInfoConfig.getTransLogConfig().getTitle())
                .available(true)
                .jumpUrl(functionInfoConfig.getTransLogConfig().getJumpUrl())
                .logoUrl(functionInfoConfig.getTransLogConfig().getLogoUrl())
                .build());
        return functionInfoList;
    }

    private String getHbPendRepayStatus(String uid, FunctionInfoConfig functionInfoConfig) {
        PendingRepaymentReq req = new PendingRepaymentReq();
        req.setUid(uid);
        req.setDayInterval(3);
        List<PendingRepaymentResp> pendingRepaymentResps = (List<PendingRepaymentResp>) loanFeignClient.getPendingRepaymentInfo(req);
        Integer pendingRepayAmount = 0;
        Integer todayRepayAmount = 0;
        boolean isToday = false;
        boolean isExceed = false;
        for (PendingRepaymentResp pendingRepaymentResp : pendingRepaymentResps) {
            if (pendingRepaymentResp.getRepayDate().after(DateUtil.getStartDateTimeOfDay(new Date()).toDate()) &&
                    pendingRepaymentResp.getRepayDate().before(DateUtil.getEndTimeOfDay(new Date()).toDate())) {
                isToday = true;
            }
            if (null != pendingRepaymentResp.getExceedDays() && pendingRepaymentResp.getExceedDays() > 0) {
                isExceed = true;
            }
            if (!commonService.isSeamless(pendingRepaymentResp.getBank()) || BankEnum.FOCUS_LOAN.name().equals(pendingRepaymentResp.getBank())) {
                pendingRepayAmount += pendingRepaymentResp.getLeftAmount();
                if (isToday) {
                    todayRepayAmount += pendingRepaymentResp.getLeftAmount();
                }
                continue;
            }
            // 无缝模式的订单
            BankStageOrderBo stageOrder = pendingRepaymentService.getStageOrderFromBankGateway(pendingRepaymentResp.getBank(), pendingRepaymentResp.getOrderNo());
            if (stageOrder != null && !CollectionUtils.isEmpty(stageOrder.getStagePlans())) {
                StagePlanResp stagePlanResp = loanStagePlanFeignClient.getRepayInfoStagePlan(pendingRepaymentResp.getPlanNo());
                BankStagePlanBo stagePlan = pendingRepaymentService.getSamePlanByStageNo(stagePlanResp.getStageNo(), stageOrder.getStagePlans());
                if (stagePlan != null) {
                    pendingRepayAmount += stagePlan.getTotalAmount();
                    if (isToday) {
                        todayRepayAmount += stagePlan.getTotalAmount();
                    }
                } else {
                    pendingRepayAmount += pendingRepaymentResp.getLeftAmount();
                    if (isToday) {
                        todayRepayAmount += pendingRepaymentResp.getLeftAmount();
                    }
                }
            }
        }
        String hbPendRepayStatus;
        if (isExceed) {
            hbPendRepayStatus = functionInfoConfig.getHbPendRepayConfig().getStatusMap().get("exceed");
        } else if (isToday) {
            hbPendRepayStatus = String.format(functionInfoConfig.getHbPendRepayConfig().getStatusMap().get("today"), MoneyUtil.decimalFormatFromFen(todayRepayAmount));
        } else if (pendingRepayAmount > 0) {
            hbPendRepayStatus = String.format(functionInfoConfig.getHbPendRepayConfig().getStatusMap().get("threeDays"), MoneyUtil.decimalFormatFromFen(pendingRepayAmount));
        } else {
            hbPendRepayStatus = functionInfoConfig.getHbPendRepayConfig().getStatusMap().get("notThreeDays");
        }
        return hbPendRepayStatus;
    }
}
