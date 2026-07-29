package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 保存记录
 * @author: wuqingwu
 * @create: 2021/11/30 17:18
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P120020)
public class CommonBindCardP120020ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P120020;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        CardTrans cardTrans = buildCardTrans(bindCardApplyContext);
        bindCardApplyContext.getBindCardApplyBo().setReqExtInfo(cardTrans.getExtInfo());
        try {
            cardTransService.insert(cardTrans);
        } catch (Exception e){
            log.warn("保存数据异常{}",e.getMessage());
            bindCardApplyContext.setHbCode(HBCode.DB_APPLY_DEAL_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.DB_APPLY_DEAL_ERROR);
        }
        return createSuccessProcessResult();
    }

    private CardTrans buildCardTrans(BindCardApplyContext bindCardApplyContext) {
        CardTrans cardTrans = new CardTrans();
        modelMapper.map(bindCardApplyContext.getBindCardApplyBo(),cardTrans);
        cardTrans.setTransStatus(TransStatus.INIT);
        cardTrans.setSystemNo(bindCardApplyContext.getBindCardApplyBo().getCardChannel());
        cardTrans.setExtInfo(fetchExtInfo(bindCardApplyContext));
        return cardTrans;
    }

    private Map<String, Object> fetchExtInfo(BindCardApplyContext bindCardApplyContext) {
        Map<String, Object> extInfo = bindCardApplyContext.getBindCardApplyBo().getReqExtInfo();
        if(extInfo == null){
            extInfo = Maps.newHashMap();
        }
        extInfo.put(CommonConst.BIZ_CONTROL_SERIAL, bindCardApplyContext.getBizControlSerial());
        extInfo.put(CommonConst.LOAN_LIFE_TOKEN, bindCardApplyContext.getLoanLifeToken());
        return extInfo;
    }
}
