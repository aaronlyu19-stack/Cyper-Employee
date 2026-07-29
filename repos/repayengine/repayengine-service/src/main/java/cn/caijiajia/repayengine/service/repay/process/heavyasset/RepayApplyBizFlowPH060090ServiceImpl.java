package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

/**
 * @description: 保存扣款单
 * @author: wuqingwu
 * @create: 2023/05/31 16:26
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060090)
public class RepayApplyBizFlowPH060090ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060090;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
            //添加还款视图埋点
            repayFlowTraceProxy.applyDeductBill(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        } catch (Exception e) {
            RE_LOG.warn(e, "扣款单持久化「PH060090」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> currentDeductBillList = repayApplyBo.getCurrentDeductBillList();
        checkDeductBillAmount(currentDeductBillList, repayApplyBo.getRepaymentBillList().get(0));
        try {
            deductBillService.batchSaveDeductBill(currentDeductBillList, CommonConst.REPAY_ENGINE);
        } catch (DuplicateKeyException e) {
            RE_LOG.warn(e, LogPayLoad.of("扣款单DeductBill持久化发生异常，插入重复，已忽略", currentDeductBillList));
        }
    }


    private void checkDeductBillAmount(List<DeductBill> deductBillList, BaseRepaymentBill repaymentBill) {
        int deductBillListAmount = deductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum();
        if (deductBillListAmount != repaymentBill.getRepayAmount()) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_BILL_AMOUNT_ERROR, "deductBillListAmount:" + deductBillListAmount + ", repayAmount:" + repaymentBill.getRepayAmount());
        }
    }
}
