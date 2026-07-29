package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;

/**
 * @description: 筛选入账单
 * @author: wuqingwu
 * @create: 2024/04/10 16:41
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170130)
public class RepayApplyBizFlowPE170130ServiceImpl extends AbstractRepayBizFlowServiceImpl {



    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170130;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyBo repayApplyBo = ((RepayApplyContext) processContext.getRequestParam()).getBo();
        List<RepaymentIncomeBill> repaymentIncomeBillList = repaymentIncomeBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo(), IncomeBillStatusEnum.INIT);
        if(CollectionUtils.isNotEmpty(repaymentIncomeBillList)){
            repaymentIncomeBillList.sort(Comparator.comparingInt(RepaymentIncomeBill::getIncomeSeqNo));
            processContext.getFacts().put(BizFlowConstants.FUND_INCOME_FINISHED, false);
            repayApplyBo.setCurrentIncomeBillNo(repaymentIncomeBillList.get(0).getIncomeBillNo());
            return;
        }

        processContext.getFacts().put(BizFlowConstants.FUND_INCOME_FINISHED, true);
        repayApplyBo.setCurrentIncomeBillNo(null);
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
