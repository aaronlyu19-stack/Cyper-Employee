package cn.caijiajia.fundcore.service.fundcore.setdefaultcard;

import cn.caijiajia.bankgateway.common.constant.boc.CardTreatStatus;
import cn.caijiajia.bankgateway.common.req.CardReq;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Slf4j
@Service
public class DefaultSetCardService implements ISetDefaultCardService {
    @Resource
    private DefaultSetCardService setCardService;
    @Autowired
    private ValidationLogService validationLogService;

    @Override
    public CardResp setDefaultCard(CardReq cardReq) {
        boolean bindCardStatus = checkBindCardStatus(cardReq.getUid(), cardReq.getCardNo());
        if (Boolean.TRUE.equals(bindCardStatus)) {
            setCardService.setDefaultCard(cardReq.getUid(), cardReq.getCardNo());
        }
        CardResp cardResp = new CardResp();
        cardResp.setCardTreatStatus(Boolean.TRUE.equals(bindCardStatus) ? CardTreatStatus.SUCCESS : CardTreatStatus.FAILED);
        cardResp.setFailMsg(Boolean.TRUE.equals(bindCardStatus) ? "" : "该卡还未签约");
        return cardResp;
    }

    /**
     * 检查是否绑卡
     *
     * @param uid    用户id
     * @param cardNo 卡号
     * @return true-改卡已绑  false-该卡未绑
     */
    public boolean checkBindCardStatus(String uid, String cardNo) {
        ValidationLog validationLog = validationLogService.querySuccessValidationLog(uid, cardNo);
        return validationLog != null;
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void setDefaultCard(String uid, String cardNo) {
        //首先清除历史默认卡设置
        setCardService.clearSetDefault(uid);
        validationLogService.updateDefaultCardOriginal(uid, cardNo);
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void clearSetDefault(String uid) {
        validationLogService.clearDefaultCardOriginal(uid);
    }
}
