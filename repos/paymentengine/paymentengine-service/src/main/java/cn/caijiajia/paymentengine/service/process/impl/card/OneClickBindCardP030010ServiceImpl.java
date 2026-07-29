package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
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
 * @description: 启动异步流程
 * @author: wuqingwu
 * @create: 2021/11/05 11:39
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P030010)
public class OneClickBindCardP030010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private ThreadPoolTaskExecutor paymentengineOneClickBindCardExecutor;
    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P030010;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {

        //新流程
        if(configFunctions.checkNewBizFlowByUid(oneClickBindCardContext.getUid())){
            BizFlowNewTask cardTask =
                    BizFlowNewTask.builder()
                            .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.ONE_HANDLE_V1_0_0))
                            .bizSerial(oneClickBindCardContext.getBizSerial())
                            .context(oneClickBindCardContext)
                            .bizSystemTriggerService(bizSystemTriggerService)
                            .build();
            try {
                paymentengineOneClickBindCardExecutor.execute(cardTask);
            } catch (CjjServerException e) {
                log.warn(HBCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                        ToStringBuilder.reflectionToString(paymentengineOneClickBindCardExecutor), ToStringBuilder.reflectionToString(oneClickBindCardContext));
                oneClickBindCardContext.setHbCode(HBCode.COMMON_TASK_SUBMIT_ERROR.getCode());
                throw PEExceptionUtils.newServerException(HBCode.COMMON_TASK_SUBMIT_ERROR);
            }
            return createSuccessProcessResult();
        }

        //老流程
        BizTask repayTask =
                BizTask.builder()
                        .bizKey(BizFlowConstants.PAYMENTENGINE_ONE_CLICK_BIND_CARD_HANDLE_FLOW)
                        .bizSerial(oneClickBindCardContext.getBizSerial())
                        .taskContext(oneClickBindCardContext)
                        .bizFlowClient(bizFlowClient)
                        .build();
        try {
            paymentengineOneClickBindCardExecutor.execute(repayTask);
        } catch (CjjServerException e) {
            log.warn(HBCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                    ToStringBuilder.reflectionToString(paymentengineOneClickBindCardExecutor), ToStringBuilder.reflectionToString(oneClickBindCardContext));
            oneClickBindCardContext.setHbCode(HBCode.COMMON_TASK_SUBMIT_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.COMMON_TASK_SUBMIT_ERROR);
        }
        return createSuccessProcessResult();
    }
}
