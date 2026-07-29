package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.request.ConfirmBindCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 受理
 * @author: wuqingwu
 * @create: 2021/12/06 14:08
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P210001)
public class CommonBindCardP210001ServiceImpl extends AbstractBizFlowServiceImpl {


    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P210001;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        ConfirmBindCardReq confirmBindCardReq = bindCardConfirmContext.getConfirmBindCardReq();
        bindCardConfirmContext.setBindCardConfirmBo(BindCardConfirmBo.builder()
                .transSerial(confirmBindCardReq.getTransSerial())
                .verifyToken(confirmBindCardReq.getVerifyToken())
                .verifyValue(confirmBindCardReq.getVerifyValue())
                .reqExtInfo(confirmBindCardReq.getReqExtInfo()).build());
        return createSuccessProcessResult();
    }
}
