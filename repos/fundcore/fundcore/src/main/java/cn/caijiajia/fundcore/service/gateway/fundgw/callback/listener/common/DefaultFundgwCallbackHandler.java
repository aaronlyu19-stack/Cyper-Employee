package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.fundcore.bo.callback.TransNotifyRespBo;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.bizflow.BizFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.BaseFgCallbackWithBizFlowHandler;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

import static cn.caijiajia.fundcore.bo.callback.TransNotifyRespBo.FAIL_CODE;
import static cn.caijiajia.fundcore.bo.callback.TransNotifyRespBo.SUCCESS_CODE;
import static cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FgCallbackByRedisAndFlowHandler.FUNDGW_CALLBACK_REDIS_KEY;
import static cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FgCallbackByRedisAndFlowHandler.REDIS_KEY;

@Slf4j
public abstract class DefaultFundgwCallbackHandler<T extends IBaseResult> extends BaseFgCallbackWithBizFlowHandler {
    @Autowired
    protected RedisSerivce redisSerivce;
    @Autowired
    protected BfTaskThreadFactory bizFlowFactory;
    @Autowired
    protected BizFlowEngineService bizFlowEngineService;
    @Autowired
    protected BizFlowService bizFlowService;

    private final static List<BizSupportEnum> NOT_BIZ_LIST = Lists.newArrayList(
            BizSupportEnum.LIMIT_ADJUST_CALL_BACK,
            BizSupportEnum.SETTEL_APPLY_NOTIFY,
            BizSupportEnum.EQUITY_NOTIFY
            );
    /**
     * @param event
     * @return
     */
    @Override
    protected String handleInternal(FundGwCallbackEvent event) {
        try {
            log.info("DefaultFundgwCallbackHandler.handleInternal() event:{}", JSON.toJSONString(event));
            T result = analyzeBizContent(event);
            log.info("DefaultFundgwCallbackHandler.handleInternal() result:{}", JSON.toJSONString(result));
            String bizSerial = getBizSerial(event, result);
            log.info("fundcore收到的回调类型{}, 处理的bizSerial:{}", event.getBizSupport().name(),  bizSerial);
            String redisKey = defineRedisKey(event, bizSerial);
            boolean checkResult = checkBizSerial(event, bizSerial) && checkResultEnsure(event, result) && checkCacheContain(event, redisKey);
            //将业务流流水号回写进回调事件,方便后续取用
            event.setBizSerial(bizSerial);
            //checkResult 如果checkResult 为false,不会拉起业务流,此种情况,回调时候不发送MQ到fundwall(没有明确回调结果,之前已经回调过等)
            event.setNotifyCheckResult(checkResult);
            // 获取业务流Key
            String bsKey = getBsKey(event);
            return checkResult ? doHandle(event, bsKey, redisKey, bizSerial, result) : success(event);
        } catch (Exception ex) {
            log.warn("处理回调异常，请求内容：{}", JSONObject.toJSONString(event), ex);
        }
        return error(event);
    }

    protected String doHandle(FundGwCallbackEvent event, String bsKey, String redisKey, String bizSerial, T result) {
        try {
            log.info("fundcore接受回调请求，存储到redis中,key:{}", redisKey);

            boolean notSaveRedis = event.getNotSaveRedis() != null && event.getNotSaveRedis();
            // 存储消息到redis中
            if (!notSaveRedis) {
                redisSerivce.setCache(redisKey, result);
            } else {
                // 重新设置redis，绕过业务流查询2分钟限制
                String callbackRedisKey = defineFundGwCallbackRedisKey(event, bizSerial);
                redisSerivce.setCache(callbackRedisKey, result);
            }

            // 拉起业务流并处理
            BfFlowInfo bfFlowInfo = getBfFlowInfo(bsKey, bizSerial);
            if (bfFlowInfo == null) {
                return error(event);
            } else if (BizFlowStatus.PAUSED.toString().equals(bfFlowInfo.getExecStatus())) {
                log.info("回调拉起业务流:【bsKey】-{},【bizSerial】-{}", bfFlowInfo.getBizKey(), bizSerial);
                bizFlowFactory.restoreTask(bizSerial, bfFlowInfo.getBizKey(), DbKeyThreadlocalStore.getBankThreadLocal());
            }
            return success(event);
        } catch (Exception ex) {
            log.warn("处理回调异常， 请求内容：{}", JSONObject.toJSONString(event), ex);
            return error(event);
        }
    }

    private BfFlowInfo getBfFlowInfo(String bsKey, String bizSerial) {
        List<BfFlowInfo> bfFlowInfos = bizFlowService.queryByBizSerial(bizSerial);

        if (CollectionUtils.isEmpty(bfFlowInfos)) {
            return null;
        }
        if (bfFlowInfos.size() == 1) {
            return bfFlowInfos.get(0);
        }

        return bfFlowInfos.stream().filter(info -> info.getBizKey().equals(bsKey)).findFirst().orElse(null);

    }

    /**
     * 检查bizSerial是否存在，如果是批扣回调，则不记录日志
     */
    protected boolean checkBizSerial(FundGwCallbackEvent event, String bizSerial) {
        if (NOT_BIZ_LIST.contains(event.getBizSupport())) {
            return false;
        }
        if (StringUtils.isBlank(bizSerial)) {
            if (BizSupportEnum.LIMIT_CHANGES_NOTIFY == event.getBizSupport()) {
                log.info("哈银调额调价无需后续业务流bizSerial, event:{}", JSONObject.toJSONString(event));
                return false;
            }
            if (BizSupportEnum.BATCH_DEDUCT_NOTIFY != event.getBizSupport()) {
                log.warn("找不到对应业务流bizSerial, event:{}", JSONObject.toJSONString(event));
            }
            return false;
        }
        return true;
    }

    /**
     * 检查通知内容是否成功或失败
     */
    protected boolean checkResultEnsure(FundGwCallbackEvent event, T result) {
        if (result != null) {
            if (result.getStatus().name().equals(StatusEnum.SUCCESS.toString()) || result.getStatus().name().equals(StatusEnum.FAIL.toString())
                    || result.getStatus().name().equals(StatusEnum.BACK_TRACKING.toString())) {
                return true;
            }
        }
        log.info("回调请求非明确的结果，event:{}", JSONObject.toJSONString(event));
        return false;
    }

    /**
     * 检查缓存中是否包含
     */
    protected boolean checkCacheContain(FundGwCallbackEvent event, String redisKey) {
        if (redisSerivce.cacheContain(redisKey)) {
            log.info("回调请求已收到，缓存中存在回调结果，event:{}", JSONObject.toJSONString(event));
            return false;
        }
        return true;
    }

    /**
     * 定义redisKey
     */
    protected String defineRedisKey(FundGwCallbackEvent event, String bizSerial) {
        return String.format(REDIS_KEY, event.getBank().toString(), event.getBizSupport().name(), bizSerial);
    }

    protected String defineFundGwCallbackRedisKey(FundGwCallbackEvent event, String bizSerial) {
        return String.format(FUNDGW_CALLBACK_REDIS_KEY, event.getBank().toString(), event.getBizSupport().name(), bizSerial);
    }

    /**
     * 解析业务数据内容
     *
     * @return
     */
    protected T analyzeBizContent(FundGwCallbackEvent event) {
        Type type = getClass().getGenericSuperclass();
        Type trueType = ((ParameterizedType) type).getActualTypeArguments()[0];
        log.info("DefaultFundgwCallbackHandler.analyzeBizContent trueType:{},{}",trueType,type);
        return JSONObject.parseObject(event.getContent(), (Class<T>) trueType);
    }

    /**
     * 获取业务流的值
     *
     * @return
     */
    protected abstract String getBizSerial(FundGwCallbackEvent event, T result);

    /**
     * 错误处理
     *
     * @return
     */
    protected String error(FundGwCallbackEvent event) {
        TransNotifyRespBo result = TransNotifyRespBo.builder()
                .code(FAIL_CODE)
                .msg("fail").build();
        return JSONObject.toJSONString(result);
    }

    /**
     * 业务成功
     *
     * @return
     */
    protected String success(FundGwCallbackEvent event) {
        if(BizSupportEnum.LIMIT_ADJUST_CALL_BACK.equals(event.getBizSupport())){
            return successCallBack(event);
        }
        TransNotifyRespBo result = TransNotifyRespBo.builder()
                .code(SUCCESS_CODE)
                .msg("success").build();
        result.setCallbackData(buildBody(analyzeBizContent(event)));
        return JSONObject.toJSONString(result);
    }

    /**
     *  回调返回报文中的参数
     * @param result
     * @return
     */
    abstract public JSONObject buildBody(T result);

    /**
     * 业务成功
     *
     * @return
     */
    protected String successCallBack(FundGwCallbackEvent event) {
        TransNotifyRespBo result = TransNotifyRespBo.builder()
                .code(event.getCode())
                .msg(event.getMessage()).build();
        result.setCallbackData(buildBody(analyzeBizContent(event)));
        log.info("successCallBack,{}",event);
        return JSONObject.toJSONString(result);
    }
}
