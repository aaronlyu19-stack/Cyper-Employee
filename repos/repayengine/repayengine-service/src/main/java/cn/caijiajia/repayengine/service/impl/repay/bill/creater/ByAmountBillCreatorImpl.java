package cn.caijiajia.repayengine.service.impl.repay.bill.creater;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.repay.bill.creater.IBillCreatorTemplate;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author liMingLiang
 * @date 2018/12/13
 */
@Service
public class ByAmountBillCreatorImpl extends BaseBillTemplateCreator<ByAmountRepaymentBill> implements IBillCreatorTemplate {

    @Autowired
    private IRepayDataService repayDataService;


    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private Configs configs;


    @Override
    public void lockRepayApply(String repayApplyNo) {
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyNo, false);
        lockRepayApply(repayApply, null);
    }

    @Override
    public void lockRepayApply(RepayApply repayApply, List<String> stagePlanList) {
        try {
            lockRepayApply(repayApply.getUid(), repayApply.getRepayLockSerial(), repayApply.getRepayAmount(), repayApply.getRepayWay(), repayApply.getExtField());
            repayDataService.updateForProcessing(repayApply.getRepayApplyNo());
        } catch (HttpClientException e) {
            List<Integer> errorCodes = configs.getTryRepayPlanErrorCode();
            if (CollectionUtils.isNotEmpty(errorCodes) && errorCodes.contains(e.getErrorResponse().getCode())) {
                repayDataService.updateForFailed(repayApply.getRepayApplyNo(), e.getLocalizedMessage());
            } else {
                throw e;
            }
        }
    }


    private void lockRepayApply(String uid, String lockSerial, Integer amount, RepayWay repayWay, String extField) {
        loanClient.tryRepayPlans(LockPlanReq.builder()
                .uid(uid)
                .lockSerial(lockSerial)
                .lockAmount(amount)
                .deductType(calcRepayWay(repayWay, extField))
                .build());
    }

}
