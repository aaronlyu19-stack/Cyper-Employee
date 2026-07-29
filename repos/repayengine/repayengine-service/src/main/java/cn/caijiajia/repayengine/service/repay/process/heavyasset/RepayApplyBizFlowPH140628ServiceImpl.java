package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.strategy.RepayStrategyOutputBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 还款模式策略出参
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140628)
public class RepayApplyBizFlowPH140628ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140628;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        Map<String, Object> facts = processContext.getFacts();

        Object repaymentBillListObj = facts.get(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST);
        if (Objects.isNull(repaymentBillListObj)) {
            return;
        }
        List<RepayStrategyOutputBo> strategyRespBoList = JSON.parseArray(JSON.toJSONString(repaymentBillListObj), RepayStrategyOutputBo.class);
        if (CollectionUtils.size(strategyRespBoList) <= 1) {
            // 不需要拆单
            processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST);
            return;
        }
        // 校验出参，异常不处理
        if (strategyRespBoList.stream().anyMatch(this::checkStrategyResp)) {
            processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST);
            return;
        }

        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        BaseRepaymentBill baseRepaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBaseBillNo(), repayApplyBo.getRepaymentBillList());
        baseRepaymentBill.setStrategyRespBoList(strategyRespBoList);

        //清除 fact 内策略出入参信息
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST);
        processContext.getFacts().remove(RouteFactConstants.ASSET_BANK);
        processContext.getFacts().remove(RouteFactConstants.ASSET_ID);
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_REPAY_WAY);
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_PAY_TYPE);
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_PLAN_LIST);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_ORDER_NO);

    }

    private boolean checkStrategyResp(RepayStrategyOutputBo repayStrategyOutputBo) {
        if (repayStrategyOutputBo == null || repayStrategyOutputBo.getRepaySeqNo() == null
                || repayStrategyOutputBo.getRepaySeqNo() < 0 || CollectionUtils.isEmpty(repayStrategyOutputBo.getPlanNoList())) {
            return true;
        }
        return false;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
