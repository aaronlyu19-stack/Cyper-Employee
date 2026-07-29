package cn.caijiajia.lendengine.service.tracking;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.constant.LeBizActionCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.producer.LendEngineTrackingProducer;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * 处理埋点记录相关service
 *
 * @author: 黄昊
 * @date: 2025/3/20 4:53 PM
 */
@Service
@Slf4j
public class TrackingService {


    @Autowired
    private LendEngineTrackingProducer trackingProducer;


    /**
     * ST流程服务端埋点记录
     * 主要用于记录和资金配置中心相关的准入阶段的数据
     *
     * @param context    借贷路由上下文，包含借贷流程中的必要信息
     * @param assetId    资产ID，标识特定的资产
     * @param fieldName  字段名称，标识要更新的数据字段
     * @param fieldValue 字段值，该字段的新值
     * @param userValue1 用户自定义值1，用于额外的跟踪信息
     * @param userValue2 用户自定义值2，用于额外的跟踪信息
     */
    public void trackingSTRecord(LendRouteContextV3 context, String assetId, String fieldName, String fieldValue,
                                 String userValue1, String userValue2, Object custDataParam) {
        try {
            // 获取用户ID和申请业务序列号
            String uid = context.getLendRouteBoV3().getUid();
            String applyBizSerial = context.getLendRouteBoV3().getLendApplyBizSerial();
            String custData = "";
            if (Objects.nonNull(custDataParam)) {
                Map<String, Object> custDataMap = Maps.newHashMap();
                custDataMap.put(fieldName, custDataParam);
                custData = JSON.toJSONString(custDataMap);
            }
            // 构建跟踪消息
            TrackingMessage trackingMessage =
                    trackingProducer.buildTracking(context, assetId, fieldName, fieldValue, userValue1, userValue2, uid,
                            applyBizSerial, TrackingEventCode.TRADE_SERVER_PREFUNDSTFILTER,
                            LeBizActionCode.TRADE_LEND_TRAIL_BANK_FILTER.getBizActionCode(), custData);

            // 计算跟踪消息
            trackingProducer.calc(trackingMessage);
        } catch (Exception e) {
            // 记录跟踪错误日志
            LELog.warn(log, e, () -> "trackingSTRecord error");
        }
    }

    /**
     * AD流程服务端埋点记录
     *
     * @param context 借贷路由上下文，包含借贷流程中的必要信息
     */
    public void trackingADRecord(LendRouteContextV3 context) {
        try {
            // 获取用户ID和申请业务序列号
            String uid = context.getLendRouteBoV3().getUid();
            String applyBizSerial = context.getLendRouteBoV3().getLendApplyBizSerial();
            String fieldName = "sparkingStrategy-postFundAdResult";
            Map<String, Object> custDataParam = Maps.newHashMap();
            custDataParam.put(fieldName, context.getFundInfoV3().getProcessAfterAdmission());
            String custData = JSON.toJSONString(custDataParam);
            // 构建跟踪消息
            TrackingMessage trackingMessage =
                    trackingProducer.buildTracking(context, null, fieldName, null, null, null, uid,
                            applyBizSerial, TrackingEventCode.TRADE_SERVER_PREFUNDADFILTER,
                            LeBizActionCode.TRADE_LEND_TRAIL_BANK_FILTER.getBizActionCode(), custData);

            // 计算跟踪消息
            trackingProducer.calc(trackingMessage);
        } catch (Exception e) {
            // 日志记录异常
            LELog.warn(log, e, () -> "trackingADRecord error");
        }
    }

    /**
     * 打印策略节点执行参数埋点
     *
     * @param req  执行入参
     * @param resp 执行结果返回
     */
    public void trackingSparklingRecord(ProcessContext<LightLendRouteContext> processContext, Object req, Object resp, LeBizActionCode bizActionCode) {
        try {
            LightLendRouteReq lendRouteReq = processContext.getRequestParam().getLendRouteReq();
            Map<String, Object> custDataMap = Maps.newHashMap();
            custDataMap.put("req", JSON.toJSONString(req));
            custDataMap.put("resp", JSON.toJSONString(resp));
            // 构建跟踪消息
            TrackingMessage trackingMessage =
                    TrackingMessage.builder()
                            .uid(lendRouteReq.getUid())  // 设置用户ID
                            .eventCode(bizActionCode.getEventCode())  // 设置事件代码
                            .bizActionCode(bizActionCode.getBizActionCode())  // 设置业务操作代码
                            .eventVersion(1)  // 设置事件版本号
                            .eventTime(new Date().getTime())  // 设置事件发生时间
                            .eventHierarchy(TrackingHierarchy.SERVER)  // 设置事件层次
                            .cjjId(ParameterThreadLocal.getCjjId())  // 设置CJJ ID，从线程局部变量中获取
                            .bizBehaviorId(lendRouteReq.getBizSerial())  // 流水号 loanlifetoken
                            .status(TrackingStatus.SUCCESS)  // 设置追踪状态为真
                            .ext1(lendRouteReq.getAssetType()) // 轻重类型
                            .ext2(lendRouteReq.getBizType()) // 业务类型
                            .ext3(lendRouteReq.getLendType()) // 借款类型
                            .ext4(bizActionCode.getLendStep()) // 借款步骤 此处打印接口名
                            .ext5(processContext.getBizSerial())// 当前流程执行流水号
                            .custData(JSON.toJSONString(custDataMap))
                            .build();

            // 计算跟踪消息
            trackingProducer.calc(trackingMessage);
        } catch (Exception e) {
            // 日志记录异常
            LELog.warn(log, e, () -> "trackingLendMatchCommonRecord err");
        }
    }


    /**
     * lendMatchv2 服务端通用埋点
     *
     * @param input         接口入参
     * @param bizActionCode 业务流程中节点定义编码
     */
    public void trackingLendMatchCommonRecord(LendMatchV2Input input, LeBizActionCode bizActionCode) {
        try {
            // 构建跟踪消息
            TrackingMessage trackingMessage =
                    TrackingMessage.builder()
                            .uid(input.getUid())  // 设置用户ID
                            .eventCode(bizActionCode.getEventCode())  // 设置事件代码
                            .bizActionCode(bizActionCode.getBizActionCode())  // 设置业务操作代码
                            .eventVersion(1)  // 设置事件版本号
                            .eventTime(new Date().getTime())  // 设置事件发生时间
                            .eventHierarchy(TrackingHierarchy.SERVER)  // 设置事件层次
                            .cjjId(ParameterThreadLocal.getCjjId())  // 设置CJJ ID，从线程局部变量中获取
                            .bizBehaviorId(input.getBizSerial())  // 流水号 loanlifetoken
                            .status(TrackingStatus.SUCCESS)  // 设置追踪状态为真
                            .ext1(input.getAssetType().name()) // 轻重类型
                            .ext2(input.getBizType().name()) // 业务类型
                            .ext3(input.getLendType().name()) // 借款类型
                            .ext4(bizActionCode.getLendStep()) // 借款步骤 此处打印接口名
                            .build();

            // 计算跟踪消息
            trackingProducer.calc(trackingMessage);
        } catch (Exception e) {
            // 日志记录异常
            LELog.warn(log, e, () -> "trackingLendMatchCommonRecord err");
        }
    }


}
