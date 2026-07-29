package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 轻资产解锁
 * @author: wuqingwu
 * @create: 2021/08/02 10:07
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL070070ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070070;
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

}