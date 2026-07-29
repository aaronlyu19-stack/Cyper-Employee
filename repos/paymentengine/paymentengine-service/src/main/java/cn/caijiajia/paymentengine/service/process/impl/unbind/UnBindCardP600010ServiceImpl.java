package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 保存记录
 *
 * @author: wuqingwu
 * @create: 2024/12/13 16:56
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600010)
public class UnBindCardP600010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private ModelMapper modelMapper;


    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600010;
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {

        CardTrans cardTrans = new CardTrans();
        modelMapper.map(unBindCardContext.getUnBindCardBo(),cardTrans);
        cardTrans.setTransStatus(TransStatus.INIT);
        cardTrans.setSystemNo(unBindCardContext.getUnBindCardBo().getCardChannel());
        try {
            cardTransService.insert(cardTrans);
        } catch (Exception e){
            log.warn("保存数据异常{}",e.getMessage());
            unBindCardContext.setHbCode(HBCode.DB_APPLY_DEAL_ERROR);
            throw PEExceptionUtils.newServerException(HBCode.DB_APPLY_DEAL_ERROR);
        }
        return createSuccessProcessResult();
    }
}
