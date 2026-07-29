package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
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

/**
 * @description: 还款模式策略出参
 * @author: wuqingwu
 * @create: 2024/04/02 11:33
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130628)
public class RepayApplyBizFlowPE130628ServiceImpl extends AbstractRepayBizFlowServiceImpl {



    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130628;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        Map<String, Object> facts = processContext.getFacts();
        if(facts.get(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST) == null){
            return;
        }
        List<RepayStrategyOutputBo> strategyRespBoList = JSON.parseArray(JSON.toJSONString(facts.get(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST)) , RepayStrategyOutputBo.class);
        if(CollectionUtils.isEmpty(strategyRespBoList) || strategyRespBoList.size() == 1){
            processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST);
            return;
        }
        //校验出参，异常不处理
        if(strategyRespBoList.stream().anyMatch(this::checkStrategyResp)){
            processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST);
            return;
        }

        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyBaseRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBaseBillNo(), repayApplyBo.getRepaymentBillHandleForDcpList());
        repaymentBillHandleForDcp.setStrategyRespBoList(strategyRespBoList);
        //清除fact内策略出入参信息
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_REPAYMENT_BILL_LIST);

        processContext.getFacts().remove(RouteFactConstants.ASSET_BANK);
        processContext.getFacts().remove(RouteFactConstants.ASSET_ID);
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_REPAY_WAY);
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_PAY_TYPE);
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_PLAN_LIST);

    }

    private boolean checkStrategyResp(RepayStrategyOutputBo repayStrategyOutputBo) {
        if(repayStrategyOutputBo == null || repayStrategyOutputBo.getRepaySeqNo() == null
                        || repayStrategyOutputBo.getRepaySeqNo() < 0 || CollectionUtils.isEmpty(repayStrategyOutputBo.getPlanNoList())){
            return true;
        }
        return false;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
