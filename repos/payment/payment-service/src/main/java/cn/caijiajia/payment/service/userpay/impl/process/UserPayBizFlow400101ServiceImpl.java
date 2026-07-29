package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.domain.bo.common.event.AddReContractTagEventInput;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.service.common.event.impl.AddReContractingTagHandler;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.util.PayUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 刷新轮训条件
 * 1.当前渠道幂等校验
 * 2.可轮训渠道列表维护：UserPayApplyContext.loopChannelList
 * 3.流程参数：可用渠道数量：channelListSize
 * 4.当前渠道：UserPayApplyContext.currentPayChannel
 *
 * @date 2021-08-31 11:18
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400101)
public class UserPayBizFlow400101ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private IEventService eventService;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        LinkedList<ThirdPartyChannel> loopChannelLinkedList = userPayApplyContext.getLoopChannelLinkedListFullParam();
        if (CollectionUtils.isEmpty(loopChannelLinkedList)) {
            // 无可用渠道

            TransResultBo transResultBo = buildTransResultStatusNoChannel();
            userPayApplyContext.setResultFullParam(transResultBo);
            return createSuccessProcessResult();
        }

        ThirdPartyChannel currentPartyChannel = userPayApplyContext.getCurrentRealChannelFullParam();
        if (Objects.isNull(currentPartyChannel)) {
            currentPartyChannel = loopChannelLinkedList.getFirst();
            userPayApplyContext.setCurrentRealChannelFullParam(currentPartyChannel);
            userPayApplyContext.setThirdPartyChannelFullParam(currentPartyChannel.getChannelCode());
        }

        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        TransLogInfo transLogInfo = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), currentPartyChannel, TransType.USER_PAY);
        if (Objects.isNull(transLogInfo)) {
            // 当前渠道未轮询过
            return createSuccessProcessResult();
        }

        if (!PayUtils.isFinalStatus(transLogInfo.getResult())) {
            // 异常流程：渠道轮训过 且 交易结果非终态不应该走到此节点，若走到则一路透走到查询，需要在申请中添加幂等，让其走到查询
            log.warn("UserPayBizFlow400102ServiceImpl userpay execu exception bizSerial={}, currentPayChannel={}", transLogInfo.getBizSerial(), currentPartyChannel.name());
            return createSuccessProcessResult();
        }

        if (TransResultStatus.SUCCESS.equals(transLogInfo.getResult())) {
            // 成功不再继续轮训，渠道列表清空
            loopChannelLinkedList.clear();
            return createSuccessProcessResult();
        }

        PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByBizSerialTransType(transInfoBo.getEntityTypeEnum(), transLogInfo.getBizSerial(), TransType.USER_PAY);

        if (!StringUtils.isBlank(paymentTransInfoDB.getResult())
                && PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfoDB.getResult()))) {
            // 交易已终态，不在轮询
            loopChannelLinkedList.clear();
            return createSuccessProcessResult();
        }

        // 终态，当前渠道已经轮询过，使用下一个渠道
        if (TransResultStatus.FAILED.equals(transLogInfo.getResult())) {
            // 交易失败，根据失败原因判断是否需要继续轮训
            if (needChange(PaymentConstants.USERPAY)
                    && stopChangeByMessage(transLogInfo.getMessage())) {
                // 失败不再继续轮训，渠道列表清空
                loopChannelLinkedList.clear();
                return createSuccessProcessResult();
            }

            // 保存协议签约是否重新签约事件
            saveAddReSignContractEvent(userPayApplyContext, transLogInfo);

            // 轮训到下个渠道
            loopChannelLinkedList.remove(currentPartyChannel);
            if (!CollectionUtils.isEmpty(loopChannelLinkedList)) {
                currentPartyChannel = loopChannelLinkedList.getFirst();
                userPayApplyContext.setCurrentRealChannelFullParam(currentPartyChannel);
                userPayApplyContext.setThirdPartyChannelFullParam(currentPartyChannel.getChannelCode());
            }
            return createSuccessProcessResult();
        }

        return createPausedProcessResult("渠道刷新异常，待重试");
    }

    @Override
    public void refreshFacts(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {
        // 流程参数，代收渠道列表大小
        addFactChannelListSize(userPayApplyContext, processContext);
    }

    /**
     * 保存协议签约是否重新签约事件
     * @param userPayApplyContext
     */
    private void saveAddReSignContractEvent(UserPayApplyContext userPayApplyContext, TransLogInfo transLogInfo) {
        String thirdPartyChannel = transLogInfo.getThirdPartyChannel();
        if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.USER_PAY_SAVE_ADD_RE_SIGN_CONTRACT_EVENT_GRAY_CHANNEL, thirdPartyChannel)) {
            // 代收是否更新落协议签约记录打标事件开关
            return;
        }

        try {
            TransInfoBo transInfo = userPayApplyContext.getTransInfo();
            if (!needResignContract(transInfo)) {
                // 小贷交易不更新协议签约记录
                return;
            }

            String signContractOrderNoFullParam = transInfo.getSignContractOrderNoFullParam();
            if (StringUtils.isBlank(signContractOrderNoFullParam)
                    || transLogInfo == null
                    || StringUtils.isBlank(transLogInfo.getMessage())) {
                return;
            }

            // 保存协议签约是否重新签约事件
            AddReContractTagEventInput addReContractTagEventInput = AddReContractTagEventInput.builder()
                    .uid(transLogInfo.getUid())
                    .userPayBizSerial(transLogInfo.getBizSerial())
                    .userPayFailMessage(transLogInfo.getMessage())
                    .signContractOrderNo(signContractOrderNoFullParam)
                    .thirdPartyChannel(thirdPartyChannel)
                    .build();
            String eventNo = AddReContractingTagHandler.buildEventBizSerial(addReContractTagEventInput);
            addReContractTagEventInput.setEventNo(eventNo);
            Event existEvent = eventService.getEventWithBlobsByUniqueKeyEventNo(eventNo);
            if (existEvent != null) {
                // 打标任务已存在，无需添加
                return;
            }

            Event event = AddReContractingTagHandler.buildEvent(addReContractTagEventInput);
            eventService.insertEvent(event, CommonConst.PAYMENT_SYSTEM_NAME);
        } catch (Exception e) {
            log.warn("saveAddReSignContractEvent error", e);
        }
    }

    /**
     * 是否需要重新签约
     *
     * @param transInfo 交易信息
     * @return true:需要重新签约，false:不需要重新签约
     **/
    private boolean needResignContract(TransInfoBo transInfo) {
        if (mulEntityDataShardingTableService.useXdDataTable(transInfo.getEntityTypeEnum())) {
            // 小贷交易不更新协议签约记录
            return false;
        }
        return true;
    }

    /**
     * 代收渠道大小
     *
     * @param processContext
     * @param userPayApplyContext
     */
    private void addFactChannelListSize(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {

        if (CollectionUtils.isEmpty(userPayApplyContext.getLoopChannelLinkedListFullParam())) {
            processContext.addFact(BizFlowFactConstants.CHANNEL_LIST_SIZE, 0);
            return;
        }
        processContext.addFact(BizFlowFactConstants.CHANNEL_LIST_SIZE, userPayApplyContext.getLoopChannelLinkedListFullParam().size());
    }

    private boolean stopChangeByMessage(String message) {
        // 遇到在不切换渠道列表中的话术(如:余额不足),则不自动切换代扣渠道
        List<String> stopReason = paymentConfigs.getRepayChannelStopReason();
        if (!CollectionUtils.isEmpty(stopReason)) {
            return stopReason.contains(message);
        }

        return false;
    }

    private boolean needChange(String userpay) {
        Map<String, Integer> switchs = paymentConfigs.getChannelChangeSwitchs();
        if (switchs != null) {
            Integer channelSwitch = switchs.get(userpay);
            return 1 == channelSwitch;
        }
        return false;
    }

    /**
     * 构建无可用渠道交易结果
     *
     * @return
     */
    private TransResultBo buildTransResultStatusNoChannel() {
        TransResultBo transResultBo = new TransResultBo();

        transResultBo.setTransResultStatus(TransResultStatus.FAILED);
        transResultBo.setCode(ErrorResponseConstants.NO_CHANNEL);
        transResultBo.setMessage(ErrorResponseConstants.NO_CHANNEL_MESSAGE);

        return transResultBo;
    }
}
