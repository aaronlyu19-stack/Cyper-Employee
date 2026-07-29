package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.service.repay.RepayMsgService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 发送结果消息
 * @description: 发送结果消息
 * @author: wuqingwu
 * @create: 2024/09/23 11:23
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN180050)
public class RepayApplyBizFlowPN180050ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayMsgService repayMsgService;


    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN180050;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        //灰度内
        if(Boolean.TRUE.equals(repayContext.getDeductGrayTag())){
            repayMsgService.sendResultMsg(repayContext.getRepayApply().getRepayApplyNo(),repayContext.getIncomeDetailList());
            return createSuccessProcessResult();
        }
        repayMsgService.sendRepayResultMsg(repayContext.getRepayApply().getRepayApplyNo(),repayContext.getRepayIncomeDetailList());
        return createSuccessProcessResult();
    }


}