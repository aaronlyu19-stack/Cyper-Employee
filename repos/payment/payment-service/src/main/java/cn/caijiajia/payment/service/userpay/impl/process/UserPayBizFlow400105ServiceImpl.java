package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransResultExtendKeys;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.userpay.UserPayResultMsg;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 代收结果通知
 *
 * @date 2021-08-31 11:18
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400105)
public class UserPayBizFlow400105ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private ITransService transService;

    @Autowired
    private PaymentProducer paymentProducer;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        // 1.节点校验
        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByOrderNo(transInfoBo.getEntityTypeEnum(), transInfoBo.getPaymentTransOrderNoFullParam(), TransType.USER_PAY);
        if (Objects.isNull(paymentTransInfoDB)
                || !PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfoDB.getResult()))) {
            // 终态订单信息不存在

            log.warn("Process={} paymentTrans not exist orderNo = {}", BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400105, transInfoBo.getPaymentTransOrderNoFullParam());
            return createPausedProcessResult("payment_trans信息不存在");
        }

        if ((!Objects.isNull(paymentTransInfoDB.getAsyncFlag())
                && paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.USER_PAY_SEND_RESULT_MESSAGE_ASYNC, paymentTransInfoDB.getAsyncFlag().name())
                && paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.USER_PAY_SEND_RESULT_MESSAGE_ASYNC_UID, paymentTransInfoDB.getUid()))
                || paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.USER_PAY_SEND_RESULT_MESSAGE_UID, paymentTransInfoDB.getUid())) {
            // 2.发送代收结果消息
            UserPayResultMsg userPayResultMsg = buildUserPayResultMsg(paymentTransInfoDB, transInfoBo);
            if (needSendResultMsg(transInfoBo)) {
                // 发送消息
                paymentProducer.sendUserPayResult(userPayResultMsg);
            }
        }

        return createSuccessProcessResult();
    }

    /**
     * 是否需要发送消息
     *
     * @param transInfoBo 交易信息
     * @return false：不发送消息，true：发送消息
     */
    private boolean needSendResultMsg(TransInfoBo transInfoBo) {
        EntityTypeEnum entityTypeEnum = transInfoBo.getEntityTypeEnum();
        if (mulEntityDataShardingTableService.useXdDataTable(entityTypeEnum)) {
            return false;
        }
        return true;
    }

    private UserPayResultMsg buildUserPayResultMsg(PaymentTransInfo paymentTransInfo, TransInfoBo transInfoBo) {

        UserPayResultMsg userPayResultMsg = UserPayResultMsg.mappingPaymentTransInfo2This(paymentTransInfo);

        UserPayResultMsg.PayChannelInfo payChannelInfo = userPayResultMsg.getPayChannelInfo();
        try {
            payChannelInfo.setCode(Integer.valueOf(paymentTransInfo.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("Data type convert error UserPayResultMsg.code={}", paymentTransInfo.getThirdPartyCode(), e);
        }

        userPayResultMsg.setHbCode(paymentTransInfo.getHbCode());
        // 轮询渠道列表
        List<TransLogInfo> transLogInfoList = mulEntityDataShardingTableService.listBizSerialTransTypeDesc(transInfoBo.getEntityTypeEnum(), paymentTransInfo.getBizSerial(), TransType.USER_PAY);
        if (!CollectionUtil.isEmpty(transLogInfoList)) {
            List<String> payChannelList = transLogInfoList.stream()
                    .map(TransLogInfo::getThirdPartyChannel)
                    .filter(channel -> !StringUtils.isBlank(channel) && !"null".equals(channel))
                    .collect(Collectors.toList());
            userPayResultMsg.setChannels(payChannelList);
        }

        // 扩展信息
        JSONObject extend = new JSONObject();
        // 代收申请时间
        extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, paymentTransInfo.getCreatedAt());
        // 代收交易完成时间
        extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, paymentTransInfo.getFinishAt());
        userPayResultMsg.setExtend(extend);

        return userPayResultMsg;
    }
}
