package cn.caijiajia.channelcore.service.common.card.impl;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.paymentengine.UnBindCardFeignDelegator;
import cn.caijiajia.channelcore.service.bo.card.UnBindCardInBo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.card.IUnbindCardService;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.UnBindCardReq;
import cn.caijiajia.paymentengine.common.response.UnBindCardResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 解绑卡实现类
 */
@Slf4j
@Service
public class UnbindCardServiceImpl implements IUnbindCardService {

    @Autowired
    private ICardBasicService cardBasicService;
    @Autowired
    private UnBindCardFeignDelegator unBindCardFeignDelegator;

    public boolean unbindCard(UnBindCardInBo inBo) {
        UnBindCardReq req = UnBindCardReq.builder()
                .bizSerial(inBo.getSerial())
                .cardId(inBo.getCardId())
                .uid(inBo.getUid())
                .transType(TransTypeEnum.UNBIND_CARD)
                .cardChannel(Function.valueOf(inBo.getChannel()))
                .requestSource(inBo.getChannel())
                .checkDefaultCard(true)
                .build();

        UnBindCardResp unBindCardResp;
        try {
            unBindCardResp = unBindCardFeignDelegator.unbindCard(req);
        } catch (Exception e) {
            log.warn("[{}]解绑卡异常..",inBo.getCardId(), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNBIND_CARD_ERROR);
        }

        if (Objects.isNull(unBindCardResp) || !unBindCardResp.getHbCode().equals(HBCode.HBCODE_SUCCESS_CODE.getCode())) {
            String msg = Optional.ofNullable(unBindCardResp).map(BaseResp::getMessage).orElse(ChannelBusinessErrorEnum.UNBIND_CARD_ERROR.getMsg());
            if(Objects.nonNull(unBindCardResp) && isDefaultCardUnbindFail(unBindCardResp.getHbCode())){
                throw new ServiceException(ChannelBusinessErrorEnum.DEFAULT_CARD_UNBIND_FAIL.getCode(), ChannelBusinessErrorEnum.DEFAULT_CARD_UNBIND_FAIL.getMsg());
            }
            throw new ServiceException(ChannelBusinessErrorEnum.UNBIND_CARD_ERROR.getCode(), msg);
        }

        // 保存银行卡信息并更新用户信息
        cardBasicService.updateCardStatusAndSaveLog(inBo.getSerial(),inBo.getChannel(),inBo.getCuid(),inBo.getCardNo());
        return true;
    }

    private Boolean isDefaultCardUnbindFail(Integer hbCode){
        return HBCode.UN_BIND_FUND_DEFAULT_CARD_ERROR.getCode() == hbCode || HBCode.UN_BIND_DEFAULT_CARD_ERROR.getCode() == hbCode;
    }

}
