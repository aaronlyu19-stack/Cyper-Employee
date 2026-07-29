package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.dcp.repository.DcpRepayRepositoryProxy;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;


/**
 * 还款各种单据持久化到数据库
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD030999ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private DcpRepayRepositoryProxy repositoryProxy;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D030999;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            checkRepayBillAmount(repayContext.getBo());
            //独立抽象方法，进行事务控制
            repositoryProxy.batchUpdateRepayApplyAndBills(repayContext.getBo());
        } catch (Exception e) {
            RE_LOG.warn(e, "还款各单据持久化「D030999」异常");
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void checkRepayBillAmount(RepayApplyBo bo) {
        int repaymentBillAmount = bo.getRepaymentBillList().stream()
                .mapToInt(BaseRepaymentBill::getRepayAmount)
                .sum();
        int deductBillAmount = bo.getRepaymentBillList().stream()
                .map(BaseRepaymentBill::getDeductBillList)
                .flatMap(Collection::stream)
                .mapToInt(BaseDeductBill::getDeductAmount)
                .sum();
        int repaymentBillHandleForDcpAmount = bo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::getRepayTrialPlanListComponent)
                .mapToInt(RepayTrialPlanListComponent::getRepayAmount)
                .sum();
        int repaymentBillHandleForDcpPayTypeAmount = bo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::getRepayTrialPlanListComponent)
                .map(RepayTrialPlanListComponent::getPaymentTypeList)
                .flatMap(Collection::stream)
                .mapToInt(PayToolItem::getLimitedAmount)
                .sum();
        if (bo.getRepayAmount() == repaymentBillAmount &&
                repaymentBillAmount == deductBillAmount &&
                deductBillAmount == repaymentBillHandleForDcpAmount &&
                repaymentBillHandleForDcpAmount == repaymentBillHandleForDcpPayTypeAmount) {
            return;
        }
        RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_BILL_AMOUNT_ERROR.getMsg(),
                "repayAmount:" + bo.getRepayAmount()
                        + ", repaymentBillAmount:" + repaymentBillAmount
                        + ", deductBillAmount:" + deductBillAmount
                        + ", repaymentBillHandleForDcpAmount:" + repaymentBillHandleForDcpAmount
                        + ", repaymentBillHandleForDcpPayTypeAmount:" + repaymentBillHandleForDcpPayTypeAmount));
        throw REExceptionUtils.newServerException(ErrorCode.REPAY_BILL_AMOUNT_ERROR);

    }
}
