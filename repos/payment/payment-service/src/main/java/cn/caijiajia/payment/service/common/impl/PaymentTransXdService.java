package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.manager.master.impl.PaymentTransXdRepository;
import cn.caijiajia.payment.repository.manager.master.impl.TransLogXdRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 交易信息服务类
 * 职责：控制payment_trans 及 trans_log 涉及到的原子性相关操作
 */
@Slf4j
@Service
public class PaymentTransXdService {

    @Autowired
    private TransLogXdRepository transLogXdRepository;

    @Autowired
    private PaymentTransXdRepository paymentTransXdRepository;

    /**
     * 更新交易结果到 trans_log_xd 及 payment_trans_xd
     *
     * @param transType        交易类型
     * @param bizSerial        交易流水
     * @param paymentTransInfo 交易结果信息
     * @return 更新记录数
     */
    public int updateTradeResultBizSerialTransType(TransType transType, String bizSerial, PaymentTransInfo paymentTransInfo) {
        TransLogInfo unknownTransLogInfo = transLogXdRepository.getUnknownTransByBizSerialTransType(bizSerial, transType);

        if (unknownTransLogInfo == null) {
            // trans_log 不需要更新
            return paymentTransXdRepository.updateByBizSerialTransTypeSelective(bizSerial, transType, paymentTransInfo);
        }

        // paymentTransInfo --> updateTransLog
        TransLogInfo updateRecord = new TransLogInfo();
        updateRecord.paymentTransInfo2This4UserPayFinalUpdate(paymentTransInfo, unknownTransLogInfo.getExtend());

        if (transLogXdRepository.updateFinalResultByTransSerialType(unknownTransLogInfo.getTransSerial(), unknownTransLogInfo.getTransType(), updateRecord) > 0) {
            return paymentTransXdRepository.updateByBizSerialTransTypeSelective(bizSerial, transType, paymentTransInfo);
        }

        return 0;
    }


    /**
     * 更新未知交易结果到 payment_trans_xd
     *
     * @param transType        交易类型
     * @param thirdPartyChannel 三方渠道
     * @param bizSerial        交易流水
     * @param record           交易结果信息
     * @return 影响记录数
     */
    public int updateUnknownTradeBizSerialTransTypeChannel(TransType transType, ThirdPartyChannel thirdPartyChannel, String bizSerial, PaymentTransInfo record) {
        return paymentTransXdRepository.updateBizSerialTransTypeResultChannelSelective(bizSerial, transType, TransResultStatus.UNKNOWN, thirdPartyChannel, record);
    }
}
