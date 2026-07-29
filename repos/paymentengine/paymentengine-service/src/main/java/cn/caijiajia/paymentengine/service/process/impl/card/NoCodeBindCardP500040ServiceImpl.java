package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.domain.bo.contract.CardContractBo;
import cn.caijiajia.paymentengine.domain.context.NoCodeBindCardContext;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 绑卡生成协议
 * @description: 绑卡生成协议
 * @author: wuqingwu
 * @create: 2024/08/11 17:57
 */
@Slf4j
@Process(BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500040)
public class NoCodeBindCardP500040ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private IContractService contractService;
    @Override
    public String getName() {
        return BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500040;
    }

    /**
     *
     * 流程处理
     * @param noCodeBindCardContext 上下文对象
     * @return 处理结果
     */
    @Override
    public ProcessResult process(NoCodeBindCardContext noCodeBindCardContext) {
        NoCodeBindCardReq noCodeBindCardReq = noCodeBindCardContext.getNoCodeBindCardReq();
        contractService.createCardContract(CardContractBo.builder()
                .cardId(noCodeBindCardContext.getCardId())
                .certificateNo(noCodeBindCardReq.getCertificateNo())
                .transSerial(noCodeBindCardReq.getBizSerial())
                .uid(noCodeBindCardReq.getUid())
                .cardNo(noCodeBindCardReq.getCardNo())
                .cardChannel(noCodeBindCardReq.getCardChannel())
                .build());
        return createSuccessProcessResult();
    }

}
