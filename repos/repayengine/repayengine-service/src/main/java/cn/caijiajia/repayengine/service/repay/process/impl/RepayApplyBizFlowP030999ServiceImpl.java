package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 * @deprecated 此节点有设计缺陷，已废弃。事务控制有误无法生效
 */

@Slf4j
@Builder
@Getter
@Setter
@Deprecated
public class RepayApplyBizFlowP030999ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030999;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            //独立抽象方法，进行事务控制
            batchUpdateRepayApplyAndBills(repayContext);
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            return createPausedProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    /**
     * 将repayApply解析生成的repaymentBill及DeductBill录入数据库
     *
     * @param repayContext
     */
    // @Transactional(rollbackFor = RuntimeException.class)
    public void batchUpdateRepayApplyAndBills(RepayApplyContext repayContext) {
        List<BaseDeductBill> deductBillList = Lists.newArrayList();
        repayContext.getBo().getRepaymentBillList().forEach(repaymentBill -> deductBillList.addAll(repaymentBill.getDeductBillList()));
        // 数据库状态校验
        if (!repayContext.getBo().getRepayStatus().isInit()) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATABASE_CONFUSION);
        }
        // 数据库更新
        Integer desiredAmount = deductBillList.stream().mapToInt(BaseDeductBill::getDeductAmount).sum();
        repayApplyService.updateForPreRepay(repayContext.getBo().getRepayApplyNo(), desiredAmount);
        repaymentBillService.batchSave(repayContext.getBo().getRepaymentBillList());
        deductBillService.batchSave(deductBillList);
    }
}
