package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2020/09/11 11:32
 */
@Slf4j
@Builder
@Getter
@Setter
@Deprecated //轻资产301灰度完成后删除此节点
public class RepayApplyBizFlowP070070S2ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private RedisService redisService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070070S2;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), false);
        repayContext.getBo().setRepayStatus(repayApply.getRepayStatus());
        repayContext.getBo().setRepayAmount(repayApply.getRepayAmount());
        repayContext.getBo().setRepaySuccessAmount(repayApply.getRepaySuccessAmount());
        repayContext.getBo().setRepayFailureAmount(repayApply.getRepayFailureAmount());

        if (!repayContext.getBo().getRepayStatus().isFinished()) {
            return createPausedProcessResult(String.format(ErrorCode.STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNFINISHED_REPAY_STATUS.getMsg(), repayContext.getBo().getRepayApplyNo()));
        }
        String repayLockSerial = StringUtils.isEmpty(repayContext.getBo().getRepayLockSerial()) ? repayContext.getBo().getRepayApplyNo() : repayContext.getBo().getRepayLockSerial();
        try {
            cancleRepay(repayContext, repayLockSerial);
        } catch (CjjServerException e) {
            return createPausedProcessResult(e.getLocalizedMessage());
        }

        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayLockSerial);
        //更新还款入账成功时间，入账成功时间以解锁时间为准
        deductBillList.stream().forEach(deductBill -> {
            DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
            extInfo.setRecordEndedAt(LocalDateTime.now());
            deductBill.setDeductBillExtInfo(extInfo);
            deductBillService.updateExtInfo(deductBill.getRepayApplyNo(), deductBill.getDeductBillNo(), deductBill.getDeductBillExtInfo(), CommonConst.REPAY_ENGINE);

        });
        return createSuccessProcessResult();
    }

    private void cancleRepay(RepayApplyContext repayContext, String repayLockSerial) {
        List<String> stagePlanList = repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stagePlanList)) {
            RepayApply repayApplyAll = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), true);
            List<RepayApplyStagePlanItem> stagePlanItemList = repayApplyAll.getStagePlanItemList();
            if (stagePlanItemList != null) {
                stagePlanList = stagePlanItemList.stream().map(RepayApplyStagePlanItem::getStagePlanNo).collect(Collectors.toList());
            }
        }
        try {
            stagePlanList.forEach(planNo -> {
                if (StringUtils.isNotEmpty(redisService.getString(planNo)) && redisService.getString(planNo).equals(repayContext.getBo().getRepayApplyNo())) {
                    redisService.delete(planNo);
                }
            });
        } catch (Exception e) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNKNOWN_EXCEPTION, e.getMessage(), repayLockSerial);
        }
        return;
    }
}