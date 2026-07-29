package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.dcp.repository.DcpRepayRepositoryProxy;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 保存还款单
 * @author: wuqingwu
 * @create: 2024/04/02 17:02
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE150010)
public class RepayApplyBizFlowPE150010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private DcpRepayRepositoryProxy repositoryProxy;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE150010;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyReq.PayTool payToolItem = repayApplyContext.getReq().getPayToolList().stream().filter(item -> item.getPayType() == PayType.ALIPAY_SDK || item.getPayType() == PayType.WECHAT_PAY).findAny().orElse(repayApplyContext.getReq().getPayToolList().get(0));
        processContext.getFacts().put(RouteFactConstants.STRATEGY_PARAM_PAY_TYPE,payToolItem.getPayType().name());
        if(PayType.isWechatPay(payToolItem.getPayType()) || PayType.isAliPaySDK(payToolItem.getPayType())){
            repayApplyContext.getBo().setCurrentRepaymentBillNo(repayApplyContext.getBo().getRepaymentBillList().get(0).getRepaymentBillNo());
        }
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            //独立抽象方法，进行事务控制
            repositoryProxy.batchSaveRepayBilllist(repayContext.getBo().getRepaymentBillList());
        } catch (Exception e) {
            RE_LOG.warn(e, "还款各单据持久化「PE150010」异常");
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }
}
