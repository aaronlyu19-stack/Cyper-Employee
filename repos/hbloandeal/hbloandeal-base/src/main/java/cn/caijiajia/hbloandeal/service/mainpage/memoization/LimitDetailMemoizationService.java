package cn.caijiajia.hbloandeal.service.mainpage.memoization;

import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanBank;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.service.limit.LightLimitSyncService;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountLimitsService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.service.raisecredit.RaiseCreditService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.bo.LimitComponent;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Terry on 2019/12/11.
 */
@Slf4j
@Service
public class LimitDetailMemoizationService extends AbstractMemoizationService<String, LimitDetailResp> {


    @Autowired
    private RaiseCreditService raiseCreditService;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private AccountService accountService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private AccountLimitsService accountLimitsService;

    @Autowired
    private LightLimitSyncService lightLimitSyncService;

    @Autowired
    private Configs configs;

    @Override
    protected LimitDetailResp calculation(String uid) {
        return getUserLimit(uid);
    }

    public LimitDetailResp getUserLimit(String uid) {

        lightLimitSyncService.notifySyncLightAssetsLimits(uid);
        //额度信息包含BT,TT,CASH,TT_CASH,CT,HUGE_LOAN,ENJOY_PAY
        LimitDetailResp limitDetailResp = accountLimitsService.calcLimitDetail(uid, null);
        if (limitDetailResp.getBizTypeLimitMap() == null) {
            limitDetailResp.setBizTypeLimitMap(new HashMap<>());
        }

        if(MapUtils.isEmpty(limitDetailResp.getBizTypeLimitMap())){
            return limitDetailResp;
        }
        //线下大额和其它账户
        buildOtherAccounts(uid, limitDetailResp);
        log.info(String.format("uid{%s}->LimitDetailResp:%s",uid,JSONObject.toJSONString(limitDetailResp)));

        return limitDetailResp;
    }

    private void buildOtherAccounts(String uid, LimitDetailResp limitDetailResp) {
        List<AccountResp> accountRespList = accountService.listAccountLimits(uid);
        Integer totalLimit = limitDetailResp.getTotalLimit().getLimit();
        Integer totalAvailableLimit = limitDetailResp.getTotalLimit().getAvailableLimit();
        boolean hasOrderBool = hasHugeLoanOffLineLendingOrder(uid);
        for (AccountResp accountResp : accountRespList) {
            Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(accountResp.getExpiredAt())).getDays();
            //线下大额信息
            if (BizTypeCode.isHugeLoanOffLine(accountResp.getBusinessType()) && (hasOrderBool || days >= 0)) {
                BizTypeLimit bizTypeLimit = BizTypeLimit.builder()
                        .bizType(accountResp.getBusinessType())
                        .heavyLimit(LimitComponent.builder()
                                .limit(Math.max(accountResp.getLimit(), 0))
                                .availableLimit(Math.max(accountResp.getAvailableLimit(), 0))
                                .build())
                        .totalLimit(LimitComponent.builder()
                                .limit(Math.max(accountResp.getLimit(), 0))
                                .availableLimit(Math.max(accountResp.getAvailableLimit(), 0))
                                .build())
                        .build();
                totalLimit += bizTypeLimit.getTotalLimit().getLimit();
                totalAvailableLimit += bizTypeLimit.getTotalLimit().getAvailableLimit();
                Map<String, BizTypeLimit> bizTypeLimitMap = limitDetailResp.getBizTypeLimitMap();
                bizTypeLimitMap.put(accountResp.getBusinessType(), bizTypeLimit);
                limitDetailResp.setTotalLimit(LimitComponent.builder().limit(totalLimit).availableLimit(totalAvailableLimit).build());
            }
        }

        //轻资产大额信息处理
        if (configs.getLightLoanConfig() == 1) {
            handleLargeLoanAccount(uid,limitDetailResp);
        }else{
            Map<String, BizTypeLimit> bizTypeLimitMap = limitDetailResp.getBizTypeLimitMap();
            BizTypeLimit largeLoanLimit = limitDetailResp.getBizTypeLimitMap().get(BusinessTypeEnum.HUGE_LOAN.name());
            bizTypeLimitMap.put(BizTypeCode.LARGE_LOAN.name(), largeLoanLimit);
            bizTypeLimitMap.remove(BizTypeCode.HUGE_LOAN.name());
        }
    }


    private boolean hasHugeLoanOffLineLendingOrder(String uid) {
        StageOrderInfoResp orders = loanDelegator.getOrders(uid, Lists.newArrayList(BizTypeCode.HUGE_LOAN_OFFLINE));
        List<String> lendStatusList = Lists.newArrayList(StageOrderStatus.EXCEED.name(), StageOrderStatus.LENDING.name());
        if (orders != null && orders.getOrderInfoList() != null && orders.getOrderInfoList().size() > 0) {
            for (OrderInfoResp orderInfo : orders.getOrderInfoList()) {
                if (lendStatusList.contains(orderInfo.getLendStatus())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void handleLargeLoanAccount(String uid,LimitDetailResp limitDetailResp) {
        LargeLoanBank largeLoanBank = LargeLoanBank.builder().bank("ZYCFC").assetId("ZYCFC_WF").build();
        LargeLoanChannelInfo largeLoanInfo = raiseCreditService.getUserCreditLimitForLargeLoan(uid, largeLoanBank);
        if (largeLoanInfo != null && "SUCCESS".equals(largeLoanInfo.getCreditStatus())) {
            setLimitForLargeLoan(uid, largeLoanInfo);
            if (BusinessTypeEnum.TRAFFIC_TRANSFER.equals(largeLoanInfo.getAccountType())) {
                BizTypeLimit bizTypeLimit = limitDetailResp.getBizTypeLimitMap().get(BusinessTypeEnum.BALANCE_TRANSFER.name());

                LimitComponent btLimit = bizTypeLimit.getTotalLimit();
                bizTypeLimit.getTotalLimit().setLimit(Math.max((btLimit.getLimit()!=null?btLimit.getLimit():0)-largeLoanInfo.getCreditLimit(),0));
                bizTypeLimit.getTotalLimit().setAvailableLimit(Math.max((btLimit.getAvailableLimit()!=null?btLimit.getAvailableLimit():0)-largeLoanInfo.getAvailableLimit(),0));
                LimitComponent btLightLimit = bizTypeLimit.getLightLimit();
                bizTypeLimit.getLightLimit().setLimit(Math.max((btLightLimit.getLimit()!=null?btLightLimit.getLimit():0)-largeLoanInfo.getCreditLimit(),0));
                bizTypeLimit.getLightLimit().setAvailableLimit(Math.max((btLightLimit.getAvailableLimit()!=null?btLightLimit.getAvailableLimit():0)-largeLoanInfo.getAvailableLimit(),0));
            }
            if (BusinessTypeEnum.TT_CASH.equals(largeLoanInfo.getAccountType())) {
                BizTypeLimit bizTypeLimit = limitDetailResp.getBizTypeLimitMap().get(BusinessTypeEnum.CASH.name());

                LimitComponent cashLimit = bizTypeLimit.getTotalLimit();
                bizTypeLimit.getTotalLimit().setLimit(Math.max((cashLimit.getLimit()!=null?cashLimit.getLimit():0)-largeLoanInfo.getCreditLimit(),0));
                bizTypeLimit.getTotalLimit().setAvailableLimit(Math.max((cashLimit.getAvailableLimit()!=null?cashLimit.getAvailableLimit():0)-largeLoanInfo.getAvailableLimit(),0));

                LimitComponent cashLightLimit = bizTypeLimit.getLightLimit();

                bizTypeLimit.getLightLimit().setLimit(Math.max((cashLightLimit.getLimit()!=null?cashLightLimit.getLimit():0)-largeLoanInfo.getCreditLimit(),0));
                bizTypeLimit.getLightLimit().setAvailableLimit(Math.max((cashLightLimit.getAvailableLimit()!=null?cashLightLimit.getAvailableLimit():0)-largeLoanInfo.getAvailableLimit(),0));
            }
        }

        BizTypeLimit largeLoanLimit;
        if (largeLoanInfo != null && largeLoanInfo.getCreditLimit() != null && largeLoanInfo.getCreditLimit() > 0) {
            largeLoanLimit = BizTypeLimit.builder().bizType(BizTypeCode.LARGE_LOAN.name())
                    .lightLimit(LimitComponent.builder()
                            .limit(largeLoanInfo.getCreditLimit())
                            .availableLimit(largeLoanInfo.getAvailableLimit())
                            .build())
                    .totalLimit(LimitComponent.builder()
                            .limit(largeLoanInfo.getCreditLimit())
                            .availableLimit(largeLoanInfo.getAvailableLimit())
                            .build()).build();
        } else {
            largeLoanLimit = limitDetailResp.getBizTypeLimitMap().get(BusinessTypeEnum.HUGE_LOAN.name());
        }
        Map<String, BizTypeLimit> bizTypeLimitMap = limitDetailResp.getBizTypeLimitMap();
        bizTypeLimitMap.remove(BizTypeCode.HUGE_LOAN.name());
        bizTypeLimitMap.put(BizTypeCode.LARGE_LOAN.name(), largeLoanLimit);
    }


    /**
     * 获取用户轻资产大额贷额度
     * min (Docking额度, loan额度)
     *
     * @param uid  uid
     * @param info 用户的大额贷产品信息
     */
    private void setLimitForLargeLoan(String uid, LargeLoanChannelInfo info) {
        Integer availableLimitFromDocking = null;
        Integer availableLimitFromLoan = null;
        Integer creditLimitFromDocking = null;
        Integer creditLimitFromLoan = null;

        // 从 Docking 获取可用额度信息
        CreditAccountReq creditAccountReq = CreditAccountReq.builder()
                .uid(uid)
                .bank(info.getBank())
                .assetId(info.getAssetId())
                .build();
        CreditAccountResp creditAccountResp = bankGatewayProxyService.getCreditAccountInfo(creditAccountReq);
        if (creditAccountResp != null) {
            availableLimitFromDocking = creditAccountResp.getCanLendMaxAmount();
            creditLimitFromDocking = creditAccountResp.getCreditLimit();
        }
        // 从 loan 获取可用额度信息
        AccountResp accountResp = accountService.getAccountLimit(uid, info.getAccountType().toString());
        if (accountResp != null) {
            availableLimitFromLoan = accountResp.getAvailableLimit();
            creditLimitFromLoan = accountResp.getLimit();
        }

        // min (docking可用额度, loan可用额度)
        if (availableLimitFromLoan == null || availableLimitFromDocking == null) {
            info.setAvailableLimit(0);
        } else {
            info.setAvailableLimit(Math.max(Math.min(availableLimitFromLoan, availableLimitFromDocking), 0));
        }

        // min (docking授信额度, loan授信额度)
        if (creditLimitFromLoan == null || creditLimitFromDocking == null) {
            info.setCreditLimit(0);
        } else {
            info.setCreditLimit(Math.max(Math.min(creditLimitFromLoan, creditLimitFromDocking), 0));
        }
    }
}
