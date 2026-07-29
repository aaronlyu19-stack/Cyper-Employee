package cn.caijiajia.payment.service.creditcardrepay.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
@Component
public class CreditRepayAssembleService {

    @Autowired
    private BankInfoService bankInfoService;

    public static CreditCardRepayOutput buildCreditCardRepayOutput(TransResultStatus status, String respCode, String respMsg) {
        CreditCardRepayOutput resp = new CreditCardRepayOutput();
        resp.setStatus(status);
        resp.setRespCode(respCode);
        resp.setRespMsg(respMsg);
        return resp;
    }

    public CreditCardRepayTransLogInfo assembleCreditCardRepayTransLog(CreditCardRepayInput input) {
        CreditCardRepayTransLogInfo record = new CreditCardRepayTransLogInfo();
        record.setAmount(input.getRepayAmount());
        record.setDeductAmount(input.getDeductAmount());

        record.setBizSerial(input.getBizSerial());
        record.setCreditCardBankName(bankInfoService.queryBankName(input.getCreditCardNo(), CardType.CREDIT.toString()));
        record.setCreditCardNo(input.getCreditCardNo());
        record.setDebitCardBankName(bankInfoService.queryBankName(input.getDebitCardNo(), CardType.DEBIT.toString()));
        record.setDebitCardNo(input.getDebitCardNo());
        record.setUid(input.getUid());
        record.setStatus(TransResultStatus.UNKNOWN);

        return record;
    }
}
