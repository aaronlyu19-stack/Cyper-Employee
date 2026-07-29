package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.IRepayInfoTransctionalService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 保存还款单和扣款单
 * @author: wuqingwu
 * @create: 2021/07/30 19:00
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL040999ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepayInfoTransctionalService repayInfoTransctionalService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040999;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            //独立抽象方法，进行事务控制
            repayInfoTransctionalService.batchUpdateRepayApplyAndBills(repayContext);
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

}
