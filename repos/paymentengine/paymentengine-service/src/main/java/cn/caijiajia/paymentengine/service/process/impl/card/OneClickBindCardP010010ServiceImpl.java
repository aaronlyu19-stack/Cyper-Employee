package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * @description: 写库
 * @author: wuqingwu
 * @create: 2021/11/05 11:35
 */

@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P010010)
public class OneClickBindCardP010010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private ModelMapper modelMapper;


    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P010010;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        CardTrans cardTrans = buildCardTrans(oneClickBindCardContext);
        try {
            cardTransService.insert(cardTrans);
        } catch (Exception e){
            log.warn("保存数据异常{}",e.getMessage());
            oneClickBindCardContext.setHbCode(HBCode.DB_APPLY_DEAL_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.DB_APPLY_DEAL_ERROR);
        }
        return createSuccessProcessResult();
    }

    private CardTrans buildCardTrans(OneClickBindCardContext oneClickBindCardContext) {
        CardTrans cardTrans = new CardTrans();
        modelMapper.map(oneClickBindCardContext.getOneClickBindCardApplyBo(),cardTrans);
        cardTrans.setTransStatus(TransStatus.INIT);
        Map<String, Object> extInfo = cardTrans.getExtInfo();
        if(extInfo == null){
            extInfo = Maps.newHashMap();
        }
        extInfo.put(CommonConst.APP_MARKET, ParameterThreadLocal.getAppMarket());
        extInfo.put(CommonConst.IV, Objects.toString(ParameterThreadLocal.getIv(),null));
        extInfo.put(CommonConst.OPERATION_SYSTEM,ParameterThreadLocal.getOs());
        extInfo.put(CommonConst.R_C,ParameterThreadLocal.getRequestChannel());
        cardTrans.setExtInfo(extInfo);
        return cardTrans;
    }
}
