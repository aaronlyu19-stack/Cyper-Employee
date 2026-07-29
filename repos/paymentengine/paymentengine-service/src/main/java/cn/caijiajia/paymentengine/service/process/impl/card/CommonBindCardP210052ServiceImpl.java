package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.service.process.BizFlowNewTask;
import cn.caijiajia.paymentengine.service.process.BizTask;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @description: 异步执行子流程
 * @author: wuqingwu
 * @create: 2022/05/21 13:23
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P210052)
public class CommonBindCardP210052ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ThreadPoolTaskExecutor paymentengineCommonAsyncBindCardExecutor;
    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P210052;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        //新流程
        if(configFunctions.checkNewBizFlowByUid(bindCardConfirmContext.getUid())){
            BizFlowNewTask cardTask =
                    BizFlowNewTask.builder()
                            .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.CONFIRM_SUB_BIND_FLOW))
                            .bizSerial(bindCardConfirmContext.getBizControlSerial())
                            .context(bindCardConfirmContext)
                            .bizSystemTriggerService(bizSystemTriggerService)
                            .build();
            try {
                paymentengineCommonAsyncBindCardExecutor.execute(cardTask);
            } catch (CjjServerException e) {
                log.warn(HBCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                        ToStringBuilder.reflectionToString(paymentengineCommonAsyncBindCardExecutor), ToStringBuilder.reflectionToString(paymentengineCommonAsyncBindCardExecutor));
                bindCardConfirmContext.setHbCode(HBCode.COMMON_TASK_SUBMIT_ERROR.getCode());
                throw PEExceptionUtils.newServerException(HBCode.COMMON_TASK_SUBMIT_ERROR);
            }
            return createSuccessProcessResult();
        }

        //老流程

        BizTask repayTask =
                BizTask.builder()
                        .bizKey(BizFlowConstants.PAYMENTENGINE_BIND_CARD_HANDLE_SUB_FLOW)
                        .bizSerial(bindCardConfirmContext.getBizControlSerial())
                        .taskContext(bindCardConfirmContext)
                        .bizFlowClient(bizFlowClient)
                        .build();
        try {
            paymentengineCommonAsyncBindCardExecutor.execute(repayTask);
        } catch (CjjServerException e) {
            log.warn(HBCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                    ToStringBuilder.reflectionToString(paymentengineCommonAsyncBindCardExecutor), ToStringBuilder.reflectionToString(paymentengineCommonAsyncBindCardExecutor));
            bindCardConfirmContext.setHbCode(HBCode.COMMON_TASK_SUBMIT_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.COMMON_TASK_SUBMIT_ERROR);
        }
        return createSuccessProcessResult();
    }

}
