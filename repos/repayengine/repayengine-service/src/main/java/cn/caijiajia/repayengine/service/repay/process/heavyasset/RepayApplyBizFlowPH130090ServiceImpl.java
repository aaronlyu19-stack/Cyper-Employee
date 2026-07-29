package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.repositoryproxy.RepayRepositoryProxy;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

/**
 * @description: 保存请求信息
 * @author: wuqingwu
 * @create: 2023/08/23 11:51
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130090)
public class RepayApplyBizFlowPH130090ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);


    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;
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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130090;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {

            //保存还款请求数据
            repayRepositoryProxy.saveRepayApply(repayContext,Boolean.TRUE);

            //添加还款视图埋点
            repayFlowTraceProxy.repayApplyRecord(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            RE_LOG.warn(e, "保存还款申请单「PH130090」发生异常");
            throw e;
        }
        return createSuccessProcessResult();
    }


}
