package cn.caijiajia.payment.service.withdraw.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.withdraw.AbstractWithdrawBizFlowService;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 提现结果处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_WITHDRAW_PROCESS_NODE_400110)
public class WithdrawBizFlow400110ServiceImpl extends AbstractWithdrawBizFlowService {

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private ITransService transService;

    @Override
    protected ProcessResult process(WithdrawApplyContext withdrawApplyContext) {
        WithdrawTransInfo withdrawTransInfo = withdrawApplyContext.getWithdrawTransInfo();
        String bizSerial = withdrawTransInfo.getBizSerial();
        try {
            // 1.节点校验，代收结果
            // 交易终态校验
            PaymentTransInfo paymentTransInfoDB = paymentTransService.getByBizSerialTransType(bizSerial, TransType.WITHDRAW);
            if (PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfoDB.getResult()))) {
                // 交易已终态
                return createSuccessProcessResult();
            }

            List<TransLogInfo> transLogInfoDBList = transService.listBizSerialTransTypeDesc(bizSerial, TransType.WITHDRAW);

            if (CollectionUtils.isEmpty(transLogInfoDBList)
                    || transLogInfoDBList.size() > 1) {
                // 代付场景中 bizSerial 和 trans_log 是一对一的关系
                return createPausedProcessResult("trans log DB 数据异常");
            }
            TransLogInfo transLogInfoDB = transLogInfoDBList.get(0);
            if (!PayUtils.isFinalStatus(transLogInfoDB.getResult())) {
                // 交易非终态
                return createPausedProcessResult("trans_log 交易非终态");
            }

            // 2.构建待更新的 payment_trans 信息
            PaymentTransInfo updRecord = buildPaymentTransByTransLogInfo(transLogInfoDB);

            // 3.更新订单表中结果字段
            if (paymentTransService.updatePrepareOrUnknownBizSerialTransTypeSelect(bizSerial, TransType.WITHDRAW, updRecord) < 1) {
                // 订单表结果更新失败
                return createPausedProcessResult("更新 payment_trans 失败");
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("Process={} update paymentTrans order_no={} error", BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400110, bizSerial, e);
            return createPausedProcessResult("更新payment_trans异常");
        }
    }

    private PaymentTransInfo buildPaymentTransByTransLogInfo(TransLogInfo transLogInfo) {
        PaymentTransInfo updRecord = new PaymentTransInfo();

        updRecord.setResult(transLogInfo.getResult().name());
        updRecord.setThirdPartyMessage(transLogInfo.getMessage());
        if (transLogInfo.getCode() != null) {
            updRecord.setThirdPartyCode(String.valueOf(transLogInfo.getCode()));
        } else {
            JSONObject transLogExtendJson = transLogInfo.fetchExtend();
            if (!Objects.isNull(transLogExtendJson)
                    && !StringUtils.isBlank(transLogExtendJson.getString(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_RESP_CODE))) {
                updRecord.setThirdPartyCode(transLogExtendJson.getString(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_RESP_CODE));
            }
        }
        if (!StringUtils.isBlank(transLogInfo.getThirdPartyChannel())) {
            updRecord.setThirdPartyChannel(transLogInfo.getThirdPartyChannel());
        }

        if (!Objects.isNull(transLogInfo.getRealChannel())) {
            updRecord.setRealChannel(transLogInfo.getRealChannel());
        }

        if (StringUtils.isNotBlank(transLogInfo.getMerchSerial())) {
            updRecord.setThirdPartyMerchSerial(transLogInfo.getMerchSerial());
        }
        if (StringUtils.isNotBlank(transLogInfo.getMerchId())) {
            updRecord.setThirdPartyMerchId(transLogInfo.getMerchId());
        }
        if (transLogInfo.getMerchDate() != null) {
            updRecord.setThirdPartyMerchDay(transLogInfo.getMerchDate());
        }
        if (!StringUtils.isBlank(transLogInfo.getThirdPartySerial())) {
            updRecord.setThirdPartySerial(transLogInfo.getThirdPartySerial());
        }

        return updRecord;
    }
}
