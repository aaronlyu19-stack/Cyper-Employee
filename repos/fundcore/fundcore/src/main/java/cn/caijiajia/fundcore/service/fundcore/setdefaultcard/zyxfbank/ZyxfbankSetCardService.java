package cn.caijiajia.fundcore.service.fundcore.setdefaultcard.zyxfbank;

import cn.caijiajia.bankgateway.common.constant.boc.CardTreatStatus;
import cn.caijiajia.bankgateway.common.req.CardReq;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.setdefaultcard.DefaultSetCardService;
import cn.caijiajia.fundcore.service.fundcore.setdefaultcard.ISetDefaultCardService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXFBANK)
public class ZyxfbankSetCardService implements ISetDefaultCardService {

    @Resource
    private DefaultSetCardService setCardService;
    @Autowired
    private ValidationLogService validationLogService;

    @Override
    public CardResp setDefaultCard(CardReq cardReq) {
        boolean validationSuccess = checkBindCardStatus(cardReq.getUid(), cardReq.getCardNo());
        if (validationSuccess) {
            setCardService.setDefaultCard(cardReq.getUid(), cardReq.getCardNo());
        }
        CardResp cardResp = new CardResp();
        cardResp.setCardTreatStatus(validationSuccess ? CardTreatStatus.SUCCESS : CardTreatStatus.FAILED);
        cardResp.setFailMsg(validationSuccess ? "" : "该卡还未签约");
        return cardResp;
    }


    public boolean checkBindCardStatus(String uid, String cardNo) {
        ValidationLog validationLog = validationLogService.querySuccessValidationLog(uid, cardNo);
        return validationLog != null;
    }

}
