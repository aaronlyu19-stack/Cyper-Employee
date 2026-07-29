package cn.caijiajia.payment.service.repository.creditcardrepaypaymenttrans;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;

/**
 * @author liMingLiang
 * @date 2019-01-18
 */
public interface ICreditCardRepayPaymentTransRepository {

    long countByBizSerial(String bizSerial);

    String insert(CreditCardRepayTransLogInfo record);

    void updateStatusByTransSerial(String transSerial, TransResultStatus status, String transCode, String transMessage);

    void updateStatusByBizSerial(String bizSerial, TransResultStatus status, String transCode, String transMessage);

}
