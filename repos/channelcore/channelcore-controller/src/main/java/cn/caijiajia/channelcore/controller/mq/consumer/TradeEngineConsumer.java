package cn.caijiajia.channelcore.controller.mq.consumer;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.channelcore.components.common.BizFlowCommonExeService;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.LendStatus;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.utils.Checker;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

/**
 * 功能描述：接受协议信息
 *
 * @author 刘豪
 * @date 2024/9/18 19:04
 */
@Component
@Slf4j
public class TradeEngineConsumer {

    @Resource
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    @Resource
    private CreditDbService creditDbService;

    @Resource
    private LendDbService lendDbService;

    @Resource
    private BizFlowCommonExeService bizFlowCommonExeService;

    /**
     * 接收授信审核消息，重新唤起bizflow
     *
     * @param message 协议通过消息
     */
    public void receiveAuditingMsg(@Payload String message) {
        log.info("receive message: {}", JSON.toJSONString(message));
        String lawId = Optional.ofNullable(message).map(JSONObject::parseObject).map(json -> json.getString("lawId")).orElse(null);
        String status = Optional.ofNullable(message).map(JSONObject::parseObject).map(json -> json.getString("status")).orElse(null);
        try {
            Checker.checkTrueThrowSeverException(StringUtils.isNoneBlank(lawId, status), ChannelBusinessErrorEnum.PARAM_ERROR, "参数都为空");
            Checker.checkTrueThrowSeverException(SubmitStatusEnum.AUDITING.name().equals(status), ChannelBusinessErrorEnum.CREDIT_SYNC_NOT_FINAL_STATUS, "同步状态不正确");
            UserApplyLog userApplyLog = creditDbService.findUserApplyLogByLawId(lawId);
            Checker.checkTrueThrowSeverException(Objects.nonNull(userApplyLog), ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            Checker.checkTrueThrowSeverException(SubmitStatusEnum.SUBMIT_SUCCESS.name().equals(userApplyLog.getStatus()), ChannelBusinessErrorEnum.CREDIT_SYNC_NOT_FINAL_STATUS, "当前状态不能同步");
            // 重新唤起bizflow
            String bizKey = bizFlowCommonExeService.getBizKey(BizSceneEnum.APPLY);
            planBizSystemTriggerService.rerunSystemPlanV2(bizKey, userApplyLog.getLawId(), true);
        } catch (Exception e) {
            log.info("receive message error: {}", lawId, e);
        }


    }

    /**
     * 接收借款结果消息，重新唤起bizflow
     *
     * @param message 协议通过消息
     */
    public void receiveLendResultMsg(@Payload String message) {
        log.info("receive message: {}", JSON.toJSONString(message));
        String bizSerial = Optional.ofNullable(message).map(JSONObject::parseObject).map(json -> json.getString("bizSerial")).orElse(null);
        String status = Optional.ofNullable(message).map(JSONObject::parseObject).map(json -> json.getString("applyStatus")).orElse(null);
        try {
            Checker.checkTrueThrowSeverException(StringUtils.isNoneBlank(bizSerial, status), ChannelBusinessErrorEnum.PARAM_ERROR, "参数都为空");
            Checker.checkTrueThrowSeverException(LendStatus.lent.name().equals(status) || LendStatus.lendFailed.name().equals(status), ChannelBusinessErrorEnum.LEND_SUBMIT_HANDLE, "同步状态不正确");
            LendOrderExt lendOrder = lendDbService.findLendOrderExtOneBySerial(bizSerial, null);
            Checker.checkTrueThrowSeverException(Objects.nonNull(lendOrder), ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
            Checker.checkTrueThrowSeverException(LendSubmitStatusEnum.LENDING.name().equals(lendOrder.getStatus()), ChannelBusinessErrorEnum.LEND_SUBMIT_HANDLE, "当前状态不能同步");
            // 重新唤起bizflow
            String bizKey = bizFlowCommonExeService.getBizKey(BizSceneEnum.LEND);
            planBizSystemTriggerService.rerunSystemPlanV2(bizKey, lendOrder.getInnerSerial(), true);
        } catch (Exception e) {
            log.info("receive message error: {}", bizSerial, e);
        }
    }

    /**
     * 接收借款结果消息，重新唤起bizflow
     *
     * @param message 协议通过消息
     */
    public void receiveLendAuditingMsg(@Payload String message) {
        log.info("receive message: {}", JSON.toJSONString(message));
        String bizSerial = Optional.ofNullable(message).map(JSONObject::parseObject).map(json -> json.getString("bizSerial")).orElse(null);
        try {
            LendOrderExt lendOrder = lendDbService.findLendOrderExtOneBySerial(bizSerial, null);
            Checker.checkTrueThrowSeverException(Objects.nonNull(lendOrder), ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
            // 重新唤起bizflow
            String bizKey = bizFlowCommonExeService.getBizKey(BizSceneEnum.LEND);
            planBizSystemTriggerService.rerunSystemPlanV2(bizKey, lendOrder.getInnerSerial(), true);
        } catch (Exception e) {
            log.info("receive message error: {}", bizSerial, e);
        }
    }

}
