package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @desc：初始化支付工具
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030080ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030080;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (repayContext instanceof RepayApplyContext) {
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_CATEGORY,
                    ((RepayApplyContext) repayContext).getBo().getRepayCategory().name());
        }

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            List<PayToolItem> payToolItemList = payToolsHandler.refreshPayTools(repayContext.getBo().getPayToolItemList());
            repayContext.getBo().setPayToolItemList(payToolItemList);
        } catch (CjjClientException | CjjServerException ce) {
            RE_LOG.warn(ce, "初始化支付工具「P030080」发生异常");
            repayContext.setMessage(ce.getMessage());
            return createErrorProcessResult(ce.getMessage());
        }
        return createSuccessProcessResult();
    }
}
