package cn.caijiajia.lendengine.service.loan;

import cn.caijiajia.lendengine.common.req.QueryStageOrdersReq;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.safetyrpc.CommonOrderQueryInput;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.msg.dataanalysis.LoanSuccessMsg;
import cn.caijiajia.loan.common.resp.AccountLimitResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @program loan
 * @description:
 * @author: moruihai
 * @create: 2020/04/30 14:38
 */

@Service
public class LEDataAnalysisProxyService {


    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private LoanWrapperService loanWrapperService;

    @Autowired
    private SafetyRpc safetyRpc;

    private static int sumFeeFromNew(List<StagePlanNewBo> stagePlans) {
        int result = 0;
        for (StagePlanNewBo stagePlan : stagePlans) {
            result += ObjectUtils.defaultIfNull(stagePlan.getInterest(), 0);
        }
        return result;
    }

    /**
     * @deprecated 此方法依赖防腐层需弃用
     */
    @Deprecated
    public LoanSuccessMsg toLoanSuccessMsg(OrderInfoLCBo stageOrder, List<StagePlanNewBo> newStagePlans) {
        LoanSuccessMsg msg = new LoanSuccessMsg();
        msg.setUid(stageOrder.getUid());
        msg.setOrderNo(stageOrder.getOrderNo());
        msg.setBank(stageOrder.getBank());
        msg.setAssetId(stageOrder.getAssetId());
        msg.setTotalStages(stageOrder.getStage());
        msg.setPrincipal(stageOrder.getPrincipal());
        //查询额度
        List<AccountLimitResp> accountLimits = getAccountsLimit(stageOrder.getUid(), Arrays.asList(stageOrder.getBusinessType()));
        AccountLimitResp accountLimitResp = CollectionUtils.isNotEmpty(accountLimits) ? accountLimits.get(0) : new AccountLimitResp();
        msg.setCreditLimit(accountLimitResp.getLimit());
        msg.setAvailableLimit(accountLimitResp.getAvailableLimit());

        msg.setAnnualFeeRate(stageOrder.getAnnualFeeRate());
        Integer lendCountByType = this.countLendTime(stageOrder.getUid(), stageOrder.getBusinessType());
        msg.setLendCountByType(lendCountByType);
        msg.setFee(sumFeeFromNew(newStagePlans));
        msg.setBusinessType(stageOrder.getBusinessType());
        return msg;
    }

    /**
     * {@link LEDataAnalysisProxyService#toLoanSuccessMsg}
     */
    @SuppressWarnings("DuplicatedCode")
    public LoanSuccessMsg toLoanSuccessMsgV2(OrderInfoLCBo stageOrder, List<StagePlanNewBo> newStagePlans) {
        LoanSuccessMsg msg = new LoanSuccessMsg();
        msg.setUid(stageOrder.getUid());
        msg.setOrderNo(stageOrder.getOrderNo());
        msg.setBank(stageOrder.getBank());
        msg.setAssetId(stageOrder.getAssetId());
        msg.setTotalStages(stageOrder.getStage());
        msg.setPrincipal(stageOrder.getPrincipal());
        //查询额度
        List<AccountLimitResp> accountLimits = getAccountsLimit(stageOrder.getUid(), Lists.newArrayList(stageOrder.getBusinessType()));
        AccountLimitResp accountLimitResp = CollectionUtils.isNotEmpty(accountLimits) ? accountLimits.get(0) : new AccountLimitResp();
        msg.setCreditLimit(accountLimitResp.getLimit());
        msg.setAvailableLimit(accountLimitResp.getAvailableLimit());

        msg.setAnnualFeeRate(stageOrder.getAnnualFeeRate());
        Integer lendCountByType = this.countLendTime(stageOrder.getUid(), stageOrder.getBusinessType());
        msg.setLendCountByType(lendCountByType);
        msg.setFee(sumFeeFromNew(newStagePlans));
        msg.setBusinessType(stageOrder.getBusinessType());
        return msg;
    }

    /**
     * 查询账户和额度信息
     *
     * @param uid
     * @return
     */
    public List<AccountLimitResp> getAccountsLimit(String uid, List<String> businessTypes) {
        List<GetLimitResp> getLimitResps = creditAccountFeignClient.listLimits(uid, businessTypes, false);
        return getLimitResps.stream().map(limitResp -> {
            AccountLimitResp accountLimitResp = new AccountLimitResp();
            accountLimitResp.setUid(uid);
            accountLimitResp.setAccountNo(limitResp.getAccountNo());
            accountLimitResp.setBusinessType(limitResp.getBusinessType());

            accountLimitResp.setLimit(limitResp.getLimit());
            accountLimitResp.setAvailableLimit(limitResp.getAvailableLimit());
            accountLimitResp.setUsedLimit(limitResp.getUsedLimit());
            accountLimitResp.setRemainAvailableLimit(limitResp.getAvailableLimit());
            return accountLimitResp;
        }).collect(Collectors.toList());
    }


    public Integer countLendTime(String uid, String businessType) {
        List<String> statusList = Lists.newArrayList();
        statusList.add(StageOrderStatus.EXCEED.toString());
        statusList.add(StageOrderStatus.LENDING.toString());
        statusList.add(StageOrderStatus.PAY_OFF.toString());

        List<String> businessTypeList = Arrays.asList(businessType);

        return (int) safetyRpc.queryOrderCount(CommonOrderQueryInput.builder()
                .uid(uid)
                .businessTypes(businessTypeList)
                .lendStatus(statusList)
                .build());
    }

}
