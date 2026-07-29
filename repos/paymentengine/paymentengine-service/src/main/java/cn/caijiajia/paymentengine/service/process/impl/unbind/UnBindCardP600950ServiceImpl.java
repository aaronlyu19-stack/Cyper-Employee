package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 更新解绑卡记录
 *
 * @author: wuqingwu
 * @create: 2024/12/21 16:49
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600950)
public class UnBindCardP600950ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;


    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600950;
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        UnBindCardBo unBindCardBo = unBindCardContext.getUnBindCardBo();
        CardTrans cardTrans = CardTrans.builder()
                .transSerial(unBindCardBo.getTransSerial())
                .transStatus(unBindCardBo.getTransStatus())
                .statusDesc(unBindCardBo.getTransStatus().getCaption().replace("绑卡",""))
                .hbCode(HBCode.HBCODE_SUCCESS_CODE.getCode())
                .build();
        if(!cardTrans.getTransStatus().isSuccessStatus()){
            cardTrans.setHbCode(unBindCardContext.getHbCode().getCode());
            cardTrans.setStatusDesc(unBindCardContext.getDesc());
        }
        try {
            cardTransService.updateByTransSerial(cardTrans);
        } catch (Exception e){
            log.warn("更新数据异常{}",e.getMessage());
            unBindCardContext.setHbCode(HBCode.DB_APPLY_DEAL_ERROR);
            throw PEExceptionUtils.newServerException(HBCode.DB_APPLY_DEAL_ERROR);
        }
        return createSuccessProcessResult();
    }
}
