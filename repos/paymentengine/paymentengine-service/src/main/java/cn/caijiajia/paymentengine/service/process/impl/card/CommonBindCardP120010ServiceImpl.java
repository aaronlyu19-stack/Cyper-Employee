package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.cardbin.CardBinBo;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.cardbin.ICardBinService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.ConvertUtils;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 获取卡信息
 * @author: wuqingwu
 * @create: 2021/11/30 17:17
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P120010)
public class CommonBindCardP120010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private ICardBinService cardBinService;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P120010;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        BindCardApplyBo bindCardApplyBo = bindCardApplyContext.getBindCardApplyBo();
        //如已获取过则跳过
        if(StringUtils.isNotBlank(bindCardApplyBo.getBankName())){
            return createSuccessProcessResult();
        }
        try {
            queryCardBinInfo(bindCardApplyBo);
        } catch (CjjServerException e){
            bindCardApplyContext.setHbCode(e.getCode());
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void queryCardBinInfo(BindCardApplyBo bindCardApplyBo) {
        CardBinBo cardBin = cardBinService.getCardBin(bindCardApplyBo.getCardNo(),null,null);
        if(cardBin == null  || StringUtils.isBlank(cardBin.getBankShortName())){
            throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_EMPTY_ERROR);
        }
        bindCardApplyBo.setBankCode(cardBin.getBankCode());
        bindCardApplyBo.setBankName(cardBin.getBankShortName());
        bindCardApplyBo.setCardType(ConvertUtils.covertCardType(cardBin.getCardType()));
    }
}
