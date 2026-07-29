package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.service.card.IVerifyInfoService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 异同步决策
 * @author: wuqingwu
 * @create: 2022/05/21 12:41
 */
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P210050)
public class CommonBindCardP210050ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private IVerifyInfoService verifyInfoService;

    @Autowired
    private PaymentEngineConfigFunctions configFunctions;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P210050;
    }

    @Override
    public void initFacts(ProcessContext<Context> processContext) {
        Map<String, Object> facts = processContext.getFacts();
        BindCardConfirmBo bindCardConfirmBo = ((BindCardConfirmContext) processContext.getRequestParam()).getBindCardConfirmBo();
        VerifyInfo verifyInfo = verifyInfoService.getByVerifySerial(bindCardConfirmBo.getVerifySerial());
        if(verifyInfo.getVerifyStatus().isFinishedStatus()){
            if(configFunctions.grayNewFlowByUid(bindCardConfirmBo.getUid())){
                //终态，灰度内，走新流程同步执行子流程
                facts.put(CommonConst.USE_NEW_SUB_FLOW,true);
                facts.put(CommonConst.FINISHED_VERIFY,true);
                return;
            }
            //终态，灰度外，走老流程，只有走新流程是CommonConst.FINISHED_VERIFY值才有用。
            facts.put(CommonConst.USE_NEW_SUB_FLOW,false);
            return;
        }
        //非终态，走新流程异步执行子流程。
        facts.put(CommonConst.USE_NEW_SUB_FLOW,true);
        facts.put(CommonConst.FINISHED_VERIFY,false);
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        return createSuccessProcessResult();
    }
}
