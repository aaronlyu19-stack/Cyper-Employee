package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.request.BindDefaultCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 验参、受理
 * @author: wuqingwu
 * @create: 2022/04/06 18:57
 */
@Slf4j
@Process(BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P300001)
public class BindDefaultCardP300001ServiceImpl extends AbstractBizFlowServiceImpl {
    @Override
    public String getName() {
        return BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P300001;
    }


    @Override
    public ProcessResult process(BindDefaultCardContext bindDefaultCardContext) {
        BindDefaultCardReq defaultCardReq = bindDefaultCardContext.getBindDefaultCardReq();
        bindDefaultCardContext.setBindDefaultCardBo(BindDefaultCardBo.builder()
                .uid(defaultCardReq.getUid())
                .cardId(defaultCardReq.getCardId())
                .busiType(defaultCardReq.getBusiType())
                .cardChannel(defaultCardReq.getCardChannel())
                .assetBank(defaultCardReq.getAssetBank())
                .assetId(defaultCardReq.getAssetId())
                .transType(defaultCardReq.getTransType())
                .requestSource(defaultCardReq.getRequestSource())
                .build());
        return createSuccessProcessResult();
    }
}
