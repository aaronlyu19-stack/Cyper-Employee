package cn.caijiajia.payment.mgr.consumer;

import cn.caijiajia.payment.common.constant.BPMConstant;
import cn.caijiajia.payment.common.enums.AccountBPMKeyEnum;
import cn.caijiajia.payment.mgr.service.account.AccountManageService;
import cn.caijiajia.payment.mgr.service.account.IAccountTransInfoMgrService;
import cn.caijiajia.payment.mgr.service.common.IPaymentMgrDistributedLock;
import cn.caijiajia.trade.common.bpm.bo.BpmNoticeInfo;
import cn.caijiajia.trade.common.bpm.bo.BpmTransBo;
import cn.caijiajia.trade.common.bpm.service.BPMService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Component(value = "bpmMgrConsumer")
@Slf4j
public class BpmMgrConsumer {
    @Autowired
    private BPMService bpmService;

    @Autowired
    private IPaymentMgrDistributedLock paymentMgrDistributedLock;

    @Autowired
    private IAccountTransInfoMgrService accountTransInfoMgrService;
    @Autowired
    private AccountManageService accountManageService;

    public static final String DISTRIBUTED_LOCK_KEY_TRANS_INFO_IMPORT_RULE = "trans_info_import_rule";

    /**
     * 消费状态为：STATUS_Approve bizCode配置bpm通知
     *
     * @param message
     */
    public void receiveImportRuleBpmPassedNotice(@Payload String message) {
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentMgrDistributedLock.lock(DISTRIBUTED_LOCK_KEY_TRANS_INFO_IMPORT_RULE, bpmNoticeInfo.getOrderNo(), () -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)) {
                return;
            }

            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())) {
                return;
            }
            bpmTransBo.setBpmResParam(JSON.toJSONString(bpmNoticeInfo));
            queryBpmTransBo.setUid(bpmNoticeInfo.getStartUid());
            queryBpmTransBo.setBpmProcessKey(BPMConstant.TRANS_INFO_IMPORT_RULE_CONFIG_PROCESS_KEY);
            bpmTransBo.setManager(bpmNoticeInfo.getOperator());
            bpmTransBo.setBpmStatus(bpmNoticeInfo.getStatus());
            bpmService.notificationMsgProcess(bpmNoticeInfo);
            accountTransInfoMgrService.bpmNoticeInfoProcessing(bpmTransBo, bpmNoticeInfo.getStartUid());
        });
    }

    /**
     * 消费状态为：STATUS_REJECTED bizCode配置bpm通知
     *
     * @param message
     */
    public void receiveImportRuleBpmRejectedNotice(@Payload String message) {
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentMgrDistributedLock.lock(DISTRIBUTED_LOCK_KEY_TRANS_INFO_IMPORT_RULE, bpmNoticeInfo.getOrderNo(), () -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)) {
                return;
            }

            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())) {
                return;
            }
            bpmService.notificationMsgProcess(bpmNoticeInfo);
            // 审批拒绝
            accountTransInfoMgrService.bpmNoticeInfoRejected(bpmTransBo, bpmNoticeInfo.getStartUid());
        });
    }


    /**
     * 苏商开户BPM工单结果通知
     *
     * @param message 消息对象
     */
    public void receiveOpenAccountResultNotice(@Payload String message) {
        log.info("苏商开户BPM工单结果通知:{}",message);
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentMgrDistributedLock.lock(AccountBPMKeyEnum.OPEN_ACCOUNT.getProcessKey(), bpmNoticeInfo.getOrderNo(), () -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)) {
                return;
            }

            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())) {
                return;
            }
            bpmService.notificationMsgProcess(bpmNoticeInfo);
            // 审批结束处理
            accountManageService.dealOpenAccountResult(bpmNoticeInfo);
        });
    }

    /**
     * 苏商启停用账户BPM工单结果通知
     *
     * @param message 消息对象
     */
    public void receiveEnableAccountResultNotice(@Payload String message) {
        log.info("苏商启停用账户BPM工单结果通知:{}",message);
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentMgrDistributedLock.lock(AccountBPMKeyEnum.ENABLED_ACCOUNT.getProcessKey(), bpmNoticeInfo.getOrderNo(), () -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)) {
                return;
            }

            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())) {
                return;
            }
            bpmService.notificationMsgProcess(bpmNoticeInfo);
            // 审批结束处理
            accountManageService.dealEnableAccountResult(bpmNoticeInfo);
        });
    }


    /**
     * 苏商编辑账户BPM工单结果通知
     *
     * @param message 消息对象
     */
    public void receiveEditAccountResultNotice(@Payload String message) {
        log.info("苏商编辑账户BPM工单结果通知:{}",message);
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentMgrDistributedLock.lock(AccountBPMKeyEnum.MODIFY_ACCOUNT.getProcessKey(), bpmNoticeInfo.getOrderNo(), () -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)) {
                return;
            }

            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())) {
                return;
            }
            bpmService.notificationMsgProcess(bpmNoticeInfo);
            // 审批结束处理
            accountManageService.dealEditAccountResult(bpmNoticeInfo);
        });
    }

}
