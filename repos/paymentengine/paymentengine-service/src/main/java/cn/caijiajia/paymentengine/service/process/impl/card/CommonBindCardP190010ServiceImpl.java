package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.VerifyStatusEnum;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.flowtrace.FlowTraceProxy;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 组织返回参数
 * @author: wuqingwu
 * @create: 2021/12/03 16:24
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P190010)
public class CommonBindCardP190010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private FlowTraceProxy flowTraceProxy;
    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P190010;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        //埋点
        flowTraceProxy.tryBindCardNode(bindCardApplyContext);
        BindCardApplyBo bindCardApplyBo = bindCardApplyContext.getBindCardApplyBo();
        BindCardResult bindCardResult = bindCardApplyBo.getBindCardResult();
        bindCardApplyContext.setTryBindCardResp(TryBindCardResp.builder().bizSerial(bindCardApplyBo.getBizSerial())
                .transSerial(bindCardApplyBo.getTransSerial())
                .transStatus(TransStatus.PROCESSING.name())
                .transChannel(bindCardApplyBo.getTransChannel().name())
                .verifyStatus(VerifyStatusEnum.PRE_VERIFY.name())
                .verifyType(bindCardApplyBo.getVerifyType().name())
                .verifySerial(bindCardResult.getVerifySerial())
                .verifyToken(bindCardResult.getVerifyToken())
                .build());
        return createSuccessProcessResult();
    }
}