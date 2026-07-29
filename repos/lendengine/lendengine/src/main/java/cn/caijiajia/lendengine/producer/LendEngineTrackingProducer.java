package cn.caijiajia.lendengine.producer;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
public class LendEngineTrackingProducer {

    @Autowired
    private TrackingProducer trackingProducer;

    /**
     * 计算并异步发送跟踪消息
     * <p>
     * 该方法的主要作用是处理跟踪消息的计算，并通过异步方式发送这些消息
     * 它首先记录了跟踪消息的详细信息，然后使用跟踪消息生产者（trackingProducer）异步发送这些消息
     *
     * @param trackingMessage 跟踪消息对象，包含了需要发送的消息信息
     */
    public void calc(TrackingMessage trackingMessage) {
        // 记录跟踪消息的信息，便于调试和排查问题
        LELog.debug(log, () -> "calc trackingMessage:" + JSON.toJSONString(trackingMessage));

        // 异步发送跟踪消息，提高消息发送的效率和性能
        trackingProducer.sendAsync(trackingMessage);
    }


    /**
     * 构建追踪消息
     * 该方法用于组装TrackingMessage对象，用于跟踪和记录特定业务行为和事件
     *
     * @param context       业务上下文，包含业务路由和环境信息
     * @param assetId       资产ID，用于标识特定的资产
     * @param fieldName     字段名称，用于标识数据的特定属性
     * @param fieldValue    字段值，字段的具体数值
     * @param userValue1    用户值1，额外的用户自定义值
     * @param userValue2    用户值2，另一额外的用户自定义值
     * @param uid           用户ID，用于标识用户
     * @param bizBehaviorId 业务行为ID，用于标识特定的业务行为
     * @param eventCode     事件代码，表示发生的特定事件
     * @param bizActionCode 业务操作代码，表示业务操作类型
     * @return TrackingMessage 构建的追踪消息对象，包含所有相关的信息
     */
    public TrackingMessage buildTracking(LendRouteContextV3 context, String assetId, String fieldName,
                                         String fieldValue, String userValue1, String userValue2, String uid,
                                         String bizBehaviorId, TrackingEventCode eventCode, String bizActionCode, String custData) {
        return TrackingMessage.builder()
                .uid(uid)  // 设置用户ID
                .eventCode(eventCode)  // 设置事件代码
                .bizActionCode(bizActionCode)  // 设置业务操作代码
                .eventVersion(1)  // 设置事件版本号
                .eventTime(new Date().getTime())  // 设置事件发生时间
                .eventHierarchy(TrackingHierarchy.SERVER)  // 设置事件层次
                .cjjId(ParameterThreadLocal.getCjjId())  // 设置CJJ ID，从线程局部变量中获取
                .bizBehaviorId(bizBehaviorId)  // 设置业务行为ID
                .status(TrackingStatus.SUCCESS)  // 设置追踪状态为真
                .duration(context.getBizDuration())  // 设置业务持续时间，从业务上下文中获取
                .ext1(assetId)  // 设置扩展字段1为资产ID
                .ext2(fieldName)  // 设置扩展字段2为字段名称
                .ext3(fieldValue)  // 设置扩展字段3为字段值
                .ext4(userValue1)  // 设置扩展字段4为用户值1
                .ext5(userValue2)  // 设置扩展字段5为用户值2
                .ext6(context.getLendRouteBizSerial())
                .custData(custData)
                .build();
    }

}
