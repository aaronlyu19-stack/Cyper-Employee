package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.card.ICardInfoService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.ConvertUtils;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.wrapper.card.UserInfoBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 获取用户信息
 * @author: wuqingwu
 * @create: 2021/11/30 17:15
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P110010)
public class CommonBindCardP110010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardInfoService cardInfoService;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P110010;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        BindCardApplyBo bindCardApplyBo = bindCardApplyContext.getBindCardApplyBo();
        try {
            //校验用户信息
            checkUserInfo(bindCardApplyBo);
            //校验卡信息
            checkCradInfo(bindCardApplyBo);
        } catch (CjjServerException e){
            bindCardApplyContext.setHbCode(e.getCode());
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void checkUserInfo(BindCardApplyBo bindCardApplyBo) {
        //信息校验
        cardInfoService.cardInfoCheck(bindCardApplyBo.getUid(),bindCardApplyBo.getCertificateNo(),bindCardApplyBo.getCardNo());
        if(StringUtils.isBlank(bindCardApplyBo.getUserName())){
            UserInfoBO userInfo = cardInfoService.getUserInfo(bindCardApplyBo.getUid());
            if(userInfo == null || StringUtils.isBlank(userInfo.getName())){
                throw PEExceptionUtils.newServerException(HBCode.USER_NAME_EMPTY_ERROR);
            }
            bindCardApplyBo.setUserName(userInfo.getName());
        }
    }

    private void checkCradInfo(BindCardApplyBo bindCardApplyBo) {
        if(StringUtils.isNotBlank(bindCardApplyBo.getCardId())){
            CardWrapper cardWrapper = cardInfoService.getCard(bindCardApplyBo.getUid(),bindCardApplyBo.getCardId());
            if(cardWrapper == null || cardWrapper.getCard() == null){
                throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_EMPTY_ERROR);
            }
            CardVo cardVo = cardWrapper.getCard();
            if(StringUtils.isNotBlank(bindCardApplyBo.getCardNo()) && !bindCardApplyBo.getCardNo().equals(cardVo.getCardNo())){
                throw PEExceptionUtils.newServerException(HBCode.CARD_NO_UN_SAME_ERROR);
            }
            bindCardApplyBo.setCardNo(cardVo.getCardNo());
            if(StringUtils.isBlank(bindCardApplyBo.getCardNo())){
                throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_EMPTY_ERROR);
            }
            bindCardApplyBo.setBankCode(cardVo.getUnipayBankCode());
            bindCardApplyBo.setBankName(cardVo.getBankName());
            bindCardApplyBo.setCardType(ConvertUtils.covertCardType(cardVo.getCardType()));
        }

    }

}
