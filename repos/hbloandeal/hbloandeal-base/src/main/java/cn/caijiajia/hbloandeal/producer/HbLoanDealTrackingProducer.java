package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class HbLoanDealTrackingProducer {

    @Autowired
    private LendUpgradeConfigs configs;

    @Autowired
    private TrackingProducer trackingProducer;

    public void calc(TrackingMessage trackingMessage) {
        try{
            // 异常场景下，提供一键关闭
            if (0 == configs.getLendCostKafkaGrayConfig()){
                return;
            }
            CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
            CompletableFuture.runAsync(() -> {
                commonReqParams.applyToCurrentThread();
                trackingProducer.sendAsync(trackingMessage);
            });
        }catch (Exception e){
            log.warn("calc trackingMessage error:", e);
        }

    }


    /**
     * 构建追踪消息对象
     * 该方法用于创建一个TrackingMessage对象，该对象用于跟踪和记录特定业务操作的性能和状态
     *
     * @param BizDuration   业务操作持续时间，用于跟踪业务操作的性能
     * @param accountType   账户类型，描述了操作所涉及的账户类别
     * @param bizType       业务类型，描述了操作的业务类别
     * @param lendType      借款类型
     * @param lendStep      借款步骤，表示借款过程中的具体步骤
     * @param lendScene     借款场景，描述了借款操作发生的场景
     * @param level         级别，表示操作或消息的级别
     * @param uid           用户ID，唯一标识用户
     * @param bizBehaviorId 业务行为ID，唯一标识业务行为
     * @param eventCode     事件代码，表示跟踪事件的类型
     * @param bizActionCode 业务操作代码，描述了业务操作的类型
     * @param parentBizId   父节点
     * @return 返回构建的TrackingMessage对象
     */
    public TrackingMessage buildTracking(long BizDuration, String accountType, String bizType, String lendType,
                                         String lendStep, String lendScene, String level, String uid, String bizBehaviorId,
                                         TrackingEventCode eventCode, String bizActionCode, String parentBizId
    ) {
        return TrackingMessage.builder()
                .uid(uid)  // 设置用户ID
                .eventCode(eventCode)  // 设置事件代码
                .bizActionCode(bizActionCode)  // 设置业务操作代码
                .eventVersion(1)  // 设置事件版本号
                .eventTime(new Date().getTime())  // 设置事件发生时间
                .eventHierarchy(TrackingHierarchy.SERVER)  // 设置事件层次
                .cjjId(ParameterThreadLocal.getCjjId())  // 设置CJJ ID，从线程局部变量中获取
                .bizBehaviorId(bizBehaviorId)
                .status(TrackingStatus.SUCCESS)
                .duration(System.currentTimeMillis() - BizDuration)
                .ext1(accountType)
                .ext2(bizType)
                .ext3(lendType)
                .ext4(lendStep)
                .ext5(lendScene)
                .ext6(level)
                .ext7(parentBizId)
                .build();
    }

}
