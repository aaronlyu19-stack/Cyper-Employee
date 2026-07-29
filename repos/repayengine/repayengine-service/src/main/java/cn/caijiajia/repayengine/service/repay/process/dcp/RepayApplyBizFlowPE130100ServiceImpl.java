package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 筛选还款单元数据
 * @author: wuqingwu
 * @create: 2024/04/01 18:34
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130100)
public class RepayApplyBizFlowPE130100ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130100;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (repayContext instanceof RepayApplyContext) {
            RepayApplyContext repayApplyContext = (RepayApplyContext) repayContext;

            RepayApplyBo repayApplyBo = repayApplyContext.getBo();
            List<RepaymentBillHandleForDcp> unFinishHandleList = repayApplyBo.getRepaymentBillHandleForDcpList().stream().
                    filter(item -> item.getRepayStrategyFinished() == null).collect(Collectors.toList());

            if(CollectionUtils.isEmpty(unFinishHandleList)){
                processContext.getFacts().put(BizFlowConstants.REPAY_SPLIT_FINISHED,Boolean.TRUE);
                repayApplyBo.setCurrentRepaymentBaseBillNo(null);
                return;
            }
            for (RepaymentBillHandleForDcp repaymentBillHandleForDcp : unFinishHandleList) {
                List<PayToolItem> paymentTypeList = repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList();

                if(paymentTypeList.size() > 1){
                    repaymentBillHandleForDcp.setRepayStrategyFinished(Boolean.TRUE);
                    continue;
                }

                //单支付方式，只有银行卡、支付宝批扣场景才需要走策略
                if(!PayType.DEBIT_CARD.name().equals(paymentTypeList.get(0).getPayType().name()) &&
                        !PayType.ALIPAY_API.name().equals(paymentTypeList.get(0).getPayType().name())){
                    repaymentBillHandleForDcp.setRepayStrategyFinished(Boolean.TRUE);
                    continue;
                }

                processContext.getFacts().put(BizFlowConstants.REPAY_SPLIT_FINISHED,Boolean.FALSE);
                repayApplyBo.setCurrentRepaymentBaseBillNo(repaymentBillHandleForDcp.getRepaymentBillBaseNo());
                return;
            }

            processContext.getFacts().put(BizFlowConstants.REPAY_SPLIT_FINISHED,Boolean.TRUE);
            repayApplyBo.setCurrentRepaymentBaseBillNo(null);

        }

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
