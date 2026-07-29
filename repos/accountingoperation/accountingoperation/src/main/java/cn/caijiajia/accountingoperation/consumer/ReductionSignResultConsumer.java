package cn.caijiajia.accountingoperation.consumer;

import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.constants.ConfirmScenceEnum;
import cn.caijiajia.accountingoperation.common.constants.ReductionSignResultEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.ReductionSignResultMsg;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.proxy.AccountAdjustProxy;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


/**
 * @Author: Xia Yu
 * @Description: 接收ares富强公证的结果信息
 * @Date:Create: in 2023/12/27 15:42
 */
@Component
@Slf4j
public class ReductionSignResultConsumer {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private AccountAdjustProxy accountAdjustProxy;

    @Autowired
    private AccountAdjustService accountAdjustService;


    public void handleReductionSignResultMsg(@Payload ReductionSignResultMsg message) {
        try {
            log.info("消费消息队列:{}", JSON.toJSONString(message));
            if (message == null) {
                log.warn("获取ares返回数据异常");
                return;
            }
            String workOrderNo = message.getWorkOrderNo();
            String signStatus = message.getSignStatus();
            Checker.checkAndThrowException(StringUtils.isAnyBlank(workOrderNo, signStatus), "工单号和签约状态不能为空");
            try {
                distributedLock.lock(cn.caijiajia.accountingoperation.constant.Constants.ACCOUNT_ADJUST_LOCK_PRE + workOrderNo);
                AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustProxy.queryWorkOrderRecoredByWorkOrderNo(workOrderNo);
                log.info("查询工单信息:{}", JSON.toJSONString(accountAdjustWorkOrderInfo));
                Checker.checkAndThrowException(StringUtils.isBlank(accountAdjustWorkOrderInfo.getBusiType()) ||
                        !accountAdjustWorkOrderInfo.getBusiType().equals(ConfirmScenceEnum.FPN_CONFIRM.name()), "当前调账工单不需要走富强公证流程:" + workOrderNo);
                Checker.checkAndThrowException(!accountAdjustWorkOrderInfo.getWorkOrderStatusEnum().equals(WorkOrderStatusEnum.SUCCESS),
                                            "当前调账工单状态有误," + workOrderNo + ":" + accountAdjustWorkOrderInfo.getWorkOrderStatusEnum().name());
                if (ReductionSignResultEnum.FAIL.name().equals(signStatus)) {
                    log.info("调账工单富强公证失败，工单号:{}", workOrderNo);
                    // 1. 调用loancore解锁
                    accountAdjustService.unlockOrder(accountAdjustWorkOrderInfo);
                    // 2. 工单失效
                    accountAdjustProxy.endWorkOrder(workOrderNo, WorkOrderStatusEnum.SUCCESS.getBizName(), WorkOrderStatusEnum.FAIL, "富强公证失败");

                }else if (ReductionSignResultEnum.SUCCESS.name().equals(signStatus)) {
                    log.info("调账工单富强公证成功，工单号:{}", workOrderNo);
                    Checker.checkAndThrowException(StringUtils.isBlank(accountAdjustWorkOrderInfo.getBusiExtend()), "bpm审批信息为空");
                    CallbackFlowplusReq callbackFlowplusReq = JSON.parseObject(accountAdjustWorkOrderInfo.getBusiExtend(), CallbackFlowplusReq.class);
                    // 调账处理
                    accountAdjustService.handleAdjust(callbackFlowplusReq, accountAdjustWorkOrderInfo);
                    // 保存富强公证签约信息
                    accountAdjustProxy.updateAccountAdjustWorkOrderWithReductionSignResult(workOrderNo, message);
                }
            } finally {
                distributedLock.unlock(cn.caijiajia.accountingoperation.constant.Constants.ACCOUNT_ADJUST_LOCK_PRE + workOrderNo);
            }


        } catch (Exception e) {
            log.warn("接收ares富强公证的结果信息异常", e);
        }
    }
}
