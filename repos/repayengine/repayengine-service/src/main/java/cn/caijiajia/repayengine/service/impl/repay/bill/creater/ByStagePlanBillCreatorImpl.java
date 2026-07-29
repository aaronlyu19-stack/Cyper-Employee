package cn.caijiajia.repayengine.service.impl.repay.bill.creater;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.repay.bill.creater.IBillCreatorTemplate;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @author liMingLiang
 * @date 2018/12/13
 */
@Service
public class ByStagePlanBillCreatorImpl extends BaseBillTemplateCreator<ByStagePlanRepaymentBill> implements IBillCreatorTemplate {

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
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyNo, true);
        List<String> stagePlanList = repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStagePlanNo).collect(Collectors.toList());
        lockRepayApply(repayApply, stagePlanList);
    }

    @Override
    public void lockRepayApply(RepayApply repayApply, List<String> stagePlanList) {
        if (CollectionUtils.isEmpty(stagePlanList)) {
            RepayApply repayApplyAll = repayApplyService.getByRepayApplyNo(repayApply.getRepayApplyNo(), true);
            List<RepayApplyStagePlanItem> stagePlanItemList = repayApplyAll.getStagePlanItemList();
            if (stagePlanItemList != null) {
                stagePlanList = stagePlanItemList.stream().map(RepayApplyStagePlanItem::getStagePlanNo).collect(Collectors.toList());
            }
        }
        if (CollectionUtils.isEmpty(stagePlanList)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_COUNT_ERROR, "uid: " + repayApply.getUid());
        }
        try {
            lockRepayApply(repayApply.getUid(), repayApply.getRepayLockSerial(), stagePlanList, repayApply.getRepayWay(), repayApply.getExtField());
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


    private void lockRepayApply(String uid, String lockSerial, List<String> stagePlanList, RepayWay repayWay, String extField) {
        loanClient.tryRepayPlans(LockPlanReq.builder()
                .uid(uid)
                .lockSerial(lockSerial)
                .stagePlanNoList(stagePlanList)
                .deductType(calcRepayWay(repayWay, extField))
                .build());
    }
}
