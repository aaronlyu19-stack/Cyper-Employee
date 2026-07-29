package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.service.card.IBindCardService;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.card.IVerifyInfoService;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @description: 绑卡实现
 * @author: wuqingwu
 * @create: 2021/12/03 10:02
 */
@Service
@Slf4j
public class BindCardServiceImpl implements IBindCardService {

    @Autowired
    private ICardTransService cardTransService;

    @Autowired
    private IVerifyInfoService verifyInfoService;

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "paymentengineTransactionManager")
    public void dealBindCardVerifyInfo(CardTrans cardTrans, VerifyInfo verifyInfo) {
        try {
            cardTransService.updateByTransSerial(cardTrans);
            verifyInfoService.insert(verifyInfo);
        } catch (Exception e){
            log.warn(HBCode.DB_APPLY_DEAL_ERROR.getMsg(),e.getMessage());
            throw PEExceptionUtils.newServerException(HBCode.DB_APPLY_DEAL_ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "paymentengineTransactionManager")
    public void updBindCardInfo(CardTrans cardTrans, VerifyInfo verifyInfo) {
        try {
            cardTransService.updateByTransSerial(cardTrans);
            verifyInfoService.updateByVerifySerial(verifyInfo);
        } catch (Exception e){
            log.warn(HBCode.DB_APPLY_DEAL_ERROR.getMsg(),e.getLocalizedMessage());
            throw PEExceptionUtils.newServerException(HBCode.DB_APPLY_DEAL_ERROR);
        }
    }
}
