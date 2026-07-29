package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.constants.LendNodeName;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v4.LendT0Req;
import cn.caijiajia.hbloandeal.producer.HbLoanDealTrackingProducer;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 方法代理处理helper
 *
 * @author: 黄昊
 * @date: 2025/3/18 11:28 AM
 */
@Slf4j
public class MethodProxyHelper {

    private static final HbLoanDealTrackingProducer trackingProducer;

    static {
        trackingProducer = SpringContextHelper.getBean(HbLoanDealTrackingProducer.class);
    }

    public static final String METHOD_LEND_T0 = "lendT0";

    public static final String METHOD_LEND_TRY_LEND = "tryLend";

    /**
     * 方法处理代理
     *
     * @param method 请求方法
     * @return 该方法的返回信息
     */
    public static <T> T methodHandleWithTracking(Supplier<T> method, String methodName, Object reqParams) {
        try {
            // 执行请求
            T result = method.get();

            // 打印方法执行埋点
            methodTracking(reqParams, result, methodName, null);

            return result;
        } catch (Exception e) {

            // 打印方法执行异常埋点
            methodTracking(reqParams, null, methodName, e);

            // 抛出异常，不影响原有异常处理逻辑
            throw e;
        }
    }


    /**
     * 打印方法执行异常埋点
     *
     * @param reqParams  方法执行参数
     * @param methodName 方法名
     * @param e          异常
     */
    private static <T> void methodTracking(Object reqParams, T result, String methodName, Exception e) {
        try {
            // 参数转换
            TrackingMessage msg = convertTrackingMessage(reqParams, result, methodName, e);
            if (Objects.isNull(msg)) {
                return;
            }

            // 埋点打印
            trackingProducer.calc(msg);

        } catch (Exception e1) {
            log.warn("doTracking error:{},{}", JSON.toJSONString(reqParams), methodName, e1);
        }
    }

    /**
     * 埋点参数转换
     *
     * @param reqParams  请求参数
     * @param methodName 方法名
     * @return 埋点参数
     */
    static <T> TrackingMessage convertTrackingMessage(Object reqParams, T result, String methodName, Exception e) {
        TrackingMessage msg = null;
        switch (methodName) {
            case METHOD_LEND_T0:
                if(Objects.nonNull(e)){
                    msg = lendT0TrackingMessage(JSON.parseObject(JSON.toJSONString(reqParams), LendT0Req.class), e);
                }
                break;
            case METHOD_LEND_TRY_LEND:
                if (Objects.nonNull(result)) {
                    msg = tryLendTrackingMessage(JSON.parseObject(JSON.toJSONString(reqParams), TryLendV2Req.class), JSON.parseObject(JSON.toJSONString(result), TryLendV2Resp.class));
                }
                break;
            default:
                break;
        }
        return msg;
    }

    /**
     * 构建trylend接口异常埋点信息
     *
     * @param resp trylend接口返回
     * @param req  trylend接口请求参数
     * @return trylend接口异常埋点信息
     */
    private static TrackingMessage tryLendTrackingMessage(TryLendV2Req req, TryLendV2Resp resp) {
        if (Objects.isNull(resp.getAlertInfo()) && Objects.isNull(resp.getConfirmInfo())) {
            return null;
        }
        return TrackingMessage.builder()
                .uid(req.getUid())  // 设置用户ID
                .eventCode(TrackingEventCode.TRADE_SERVER_FIRSTTOTAL)  // 设置事件代码
                .bizActionCode(LendNodeName.TRY_LEND_NODE)  // 设置业务操作代码
                .eventVersion(1)  // 设置事件版本号
                .eventTime(new Date().getTime())  // 设置事件发生时间
                .eventHierarchy(TrackingHierarchy.SERVER)  // 设置事件层次
                .cjjId(ParameterThreadLocal.getCjjId())  // 设置CJJ ID，从线程局部变量中获取
                .bizBehaviorId(UUID.randomUUID().toString())
                .status(TrackingStatus.SUCCESS)
                .duration(new Date().getTime())
                .ext1(req.getAccountType())
                .ext2(req.getBizType())
                .ext3(Objects.nonNull(req.getLendType()) ? req.getLendType().name() : "")
                .ext4(Objects.nonNull(req.getScene()) ? req.getScene().name() : "")
                .ext5(resp.getReasonCode())
                .ext6(resp.getReasonDesc())
                .ext10("tryLend_err")
                .build();
    }

    /**
     * lendT0异常埋点信息
     *
     * @param req lendT0 请求参数
     * @param e   异常信息
     * @return lendT0 异常埋点信息
     */
    static TrackingMessage lendT0TrackingMessage(LendT0Req req, Exception e) {
        return TrackingMessage.builder()
                .uid(req.getUid())  // 设置用户ID
                .eventCode(TrackingEventCode.TRADE_SERVER_ENTRYLOADING)  // 设置事件代码
                .bizActionCode(LendNodeName.TRADE_LEND_ENTRY_NODE)  // 设置业务操作代码
                .eventVersion(1)  // 设置事件版本号
                .eventTime(new Date().getTime())  // 设置事件发生时间
                .eventHierarchy(TrackingHierarchy.SERVER)  // 设置事件层次
                .cjjId(ParameterThreadLocal.getCjjId())  // 设置CJJ ID，从线程局部变量中获取
                .bizBehaviorId(UUID.randomUUID().toString())
                .status(TrackingStatus.SUCCESS)
                .duration(new Date().getTime())
                .ext1(req.getAccountType())
                .ext2(req.getBizType())
                .ext3(Objects.nonNull(req.getLendType()) ? req.getLendType().name() : "")
                .ext4(Objects.nonNull(req.getScene()) ? req.getScene().name() : "")
                .ext5(e.getMessage())
                .ext10("lendT0_err")
                .build();
    }

}
