package cn.caijiajia.payment.consumer;

import cn.caijiajia.payment.common.constant.BPMConstant;
import cn.caijiajia.payment.service.manage.BizCodeConfigService;
import cn.caijiajia.payment.service.manage.MerchantConfigService;
import cn.caijiajia.payment.service.middleware.distributedlock.IPaymentDistributedLock;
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

@Component(value = "bpmConsumer")
@Slf4j
public class BPMConsumer {
    @Autowired
    private BPMService bpmService;
    @Autowired
    private IPaymentDistributedLock paymentDistributedLock;
    @Autowired
    private MerchantConfigService merchantConfigService;
    @Autowired
    private BizCodeConfigService bizCodeConfigService;
    /**
     * 消费状态为：STATUS_PASSED merchant 配置 bpm 通知
     * @param message
     */
    public void receiveMerchantBpmPassedNotice(@Payload String message) {
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentDistributedLock.lock("bpm",bpmNoticeInfo.getOrderNo(),() -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)){
                return;
            }
            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())){
              return;
            }
            bpmTransBo.setBpmResParam(JSON.toJSONString(bpmNoticeInfo));
            queryBpmTransBo.setUid(bpmNoticeInfo.getStartUid());
            queryBpmTransBo.setBpmProcessKey(BPMConstant.MERCHANT_CONFIG_PROCESS_KEY);
            BpmTransBo managerBpmTransBp = bpmService.queryManagerName(queryBpmTransBo);
            bpmTransBo.setManager(managerBpmTransBp.getManager());
            bpmTransBo.setBpmStatus(bpmNoticeInfo.getStatus());
            bpmService.notificationMsgProcess(bpmNoticeInfo);
            merchantConfigService.bpmNoticeInfoProcessing(bpmTransBo);
        });
    }

    /**
     * 消费状态为：STATUS_PASSED  merch pay 通过
     * @param message
     */
    public void receiveMerchPayOracleBpmPassedNotice(@Payload String message) {
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentDistributedLock.lock("bpm",bpmNoticeInfo.getOrderNo(),() -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)){
                return;
            }
            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())){
                return;
            }
            bpmService.notificationMsgProcess(bpmNoticeInfo);
        });
    }

    /**
     * 消费状态为：STATUS_REJECTED merchant 配置 bpm 通知
     * @param message
     */
    public void receiveMerchantBpmRejectedNotice(@Payload String message) {
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentDistributedLock.lock("bpm",bpmNoticeInfo.getOrderNo(),() -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)){
                return;
            }
            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())){
                return;
            }
            bpmService.notificationMsgProcess(bpmNoticeInfo);
        });
    }

    /**
     * 消费状态为：STATUS_REJECTED merch pay 拒绝
     * @param message
     */
    public void receiveMerchPayOracleBpmRejectedNotice(@Payload String message) {
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentDistributedLock.lock("bpm",bpmNoticeInfo.getOrderNo(),() -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)){
                return;
            }
            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())){
                return;
            }
            bpmService.notificationMsgProcess(bpmNoticeInfo);
        });
    }

    /**
     * 消费状态为：STATUS_Approve bizCode配置bpm通知
     * @param message
     */
    public void receiveBizCodeBpmPassedNotice(@Payload String message) {
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentDistributedLock.lock("bpm",bpmNoticeInfo.getOrderNo(),() -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)){
                return;
            }
            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())){
                return;
            }
            bpmTransBo.setBpmResParam(JSON.toJSONString(bpmNoticeInfo));
            queryBpmTransBo.setUid(bpmNoticeInfo.getStartUid());
            queryBpmTransBo.setBpmProcessKey(BPMConstant.BIZCODE_CONFIG_PROCESS_KEY);
            BpmTransBo managerBpmTransBp = bpmService.queryManagerName(queryBpmTransBo);
            bpmTransBo.setManager(managerBpmTransBp.getManager());
            bpmTransBo.setBpmStatus(bpmNoticeInfo.getStatus());
            bpmService.notificationMsgProcess(bpmNoticeInfo);
            bizCodeConfigService.bpmNoticeInfoProcessing(bpmTransBo);
        });
    }

    /**
     * 消费状态为：STATUS_REJECTED bizCode配置bpm通知
     * @param message
     */
    public void receiveBizCodeBpmRejectedNotice(@Payload String message){
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        paymentDistributedLock.lock("bpm",bpmNoticeInfo.getOrderNo(),() -> {
            BpmTransBo queryBpmTransBo = BpmTransBo.builder().bpmOrderNo(bpmNoticeInfo.getOrderNo()).build();
            List<BpmTransBo> bpmTransBoList = bpmService.queryByBpmTransBo(queryBpmTransBo);
            if (CollectionUtils.isEmpty(bpmTransBoList)){
                return;
            }
            BpmTransBo bpmTransBo = bpmTransBoList.get(0);
            if (ObjectUtils.isEmpty(bpmTransBo) || ObjectUtils.isNotEmpty(bpmTransBo.getBpmStatus())){
                return;
            }
            bpmService.notificationMsgProcess(bpmNoticeInfo);
        });
    }

}
