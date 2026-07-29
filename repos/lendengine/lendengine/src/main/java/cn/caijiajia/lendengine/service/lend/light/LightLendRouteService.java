package cn.caijiajia.lendengine.service.lend.light;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.req.LightTradeStrategyInfo;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.domain.TOssLog;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.impl.LendBizFlowClientImpl;
import cn.caijiajia.lendengine.lendcommonservice.service.common.SwitchConfigService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.LendConvertUtil;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogOption;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v3.SyncOssService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zengxiaojie
 */
@Service
public class LightLendRouteService {

    Logger logger = LoggerFactory.getLogger(LightLendRouteService.class);

    @Autowired
    SyncOssService syncOssService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendBizFlowClientImpl lendBizFlowClient;

    @Autowired
    private SwitchConfigService switchConfigService;

    public LendRouteV3Resp lendRoute(LightLendRouteReq req) {
        //不支持预借款，不论外部传入是否支持
        if (BizTypeCode.isApiLight(req.getBizType())) {
            req.setAllowPreLoan(0);
        }
        req.setAccountType(LendConvertUtil.calcAccountType(req.getAssetType(), req.getBizType(), null));
        LightLendRouteContext context = initContext(req);
        Map<String, Object> facts = Maps.newHashMap();
        try {
            BizflowResp resp = buildBizReqAndRunBizFlow(context);
            facts = MapUtils.isNotEmpty((resp.getFacts())) ? resp.getFacts() : Maps.newHashMap();
            if (isNotSuccess(resp)) {
                return respFail(context, resp.getMessage());
            }
            return respSuccess(context.getLendRouteResp());
        } catch (Exception e) {
            logger.warn("调用轻资产路由异常!", e);
            return respFail(context, e.getMessage());
        } finally {
            processLog(context, facts);
        }
    }

    private <T extends LightLendRouteContext> BizflowResp<T> buildBizReqAndRunBizFlow(T context) {
        BizFlowReq<T> executeReq = new BizFlowReq<>();
        // bizFlow key 转换为bizflow 1.5 的key
        executeReq.setBizKey(configs.getLendProcessBizFlow().get(LightRouteConstants.MAIN_PROCESS_KEY_V2));
        executeReq.setIgnoreNextHandleTime(true);
        executeReq.setBizSerial(context.getLendRouteReq().getBizSerial());
        executeReq.setRequestParam(context);
        Map<String, Object> facts = Maps.newHashMap();
        if (MapUtils.isNotEmpty(context.getLendRouteReq().getExtInputField())) {
            context.getLendRouteReq().getExtInputField().forEach((key, val) -> facts.put(LendRouteV3Constants.EXT_INPUT_PRE.concat(key), val));
        }
        // 轻资产交易路由策略
        buildTradeStrategyFacts(context.getLendRouteReq().getTradeStrategyInfo(), facts, context.getLendRouteReq().getUid());

        executeReq.setFacts(facts);
        // 打印debug日志，配合排查流程执行灰度切换问题，后续删除
        logger.debug("执行轻资产路由bizflow,executeReq:{}", JSON.toJSONString(executeReq));
        return lendBizFlowClient.runStatelessBizFlow(executeReq);
    }

    private LightLendRouteContext initContext(LightLendRouteReq req) {
        return LightLendRouteContext.builder()
                .lendRouteReq(req)
                .lightFundInfo(new LightLendRouteContext.LightFundInfo())
                .build();
    }

    private boolean isNotSuccess(BizflowResp<LendRouteContextV3> resp) {
        return !BizFlowStatus.SUCCESS.equals(resp.getResult());
    }

    private <T extends LendengineBaseResp> T respFail(LightLendRouteContext context, String message) {
        LendRouteV3Resp resp = context.getLendRouteResp();
        if (!ObjectUtils.isEmpty(resp)) {
            if (resp.getRespCode() == 0) {
                resp.setRespCode(500);
            }
            return (T) resp;
        }
        resp = new LendRouteV3Resp();
        resp.setRespCode(ErrorRspCode.LEND_AUDITING_ERROR.getCode());
        resp.setRespMsg(message);
        return (T) resp;
    }

    public <T extends LendengineBaseResp> T respSuccess(T resp) {
        if (resp.getRespCode() == 0) {
            resp.success();
        }
        return resp;
    }

    private void processLog(LightLendRouteContext context, Map<String, Object> facts) {
        LinkedHashMap<String, Object> logMap = new LinkedHashMap<>();
        LightLendRouteReq req = context.getLendRouteReq();
        req.setLendRouteWay(LendRouteWayEnum.LIGHT_ASSET);
        context.setLendRouteReq(req);

        logMap.put("v3轻资产入参", context.getLendRouteReq());
        logMap.put("资金可用额度", context.getAssetIdAvailableLimitMapping());
        logMap.put("预借款不可用原因", context.getPreLoanRefuseReason());
        logMap.put("白名单策略返回", context.getLightFundInfo().getWhiteListSparklingResult());
        logMap.put("基础资金池(可借款，用信、准入策略不为空)", context.getLightFundInfo().getBaseAssertIds());
        logMap.put("准入后资金池", context.getLightFundInfo().getProcessAfterAdmission());
        logMap.put("预借款准入后资金池", context.getLightFundInfo().getProcessAfterPreLoanAdmission());
        logMap.put("排序策略返回值", context.getLightSparklingResult());
        logMap.put("排序策略后资金池", context.getLightFundInfo().getProcessAfterSort());
        logMap.put("撮合后", context.getLendRouteResp());
        logMap.put("轻资产路由过滤日志", context.getLightFundInfo().getFilterLog());
        // 打印 info 日志
        LELog.info(logger, null, () -> LogPayLoad.of("lightRouteContextSimple", logMap), LogOption.of(SerializerFeature.WriteMapNullValue));
        logMap.put("资金配置中心状态可用且是轻资方资方", context.getOriginAvailableAssetIdAndBankMapping());
        logMap.put("资金配置中心与资方期数交集与额度过滤后可用资方（过滤可用额度）", context.getMixAfterAssetIdPeriodMapping());
        logMap.put("资金包对应的默认分期", context.getDefaultStage());
        logMap.put("资金配置中心配置头寸值", context.getOriginTcLightAssetMap());
        logMap.put("数据库当天实时放款额", context.getTodayLendTotalAmountByAssetId());
        logMap.put("资金配置中心与资方期数交集", context.getLendRuleAndBgwPeriodList());
        logMap.put("策略输出资金分期上下限", context.getLightFundInfo().getSupportStages());
        logMap.put("facts", facts);
        if (!EnvUtil.isProd()) {
            LELog.info(logger, null, () -> LogPayLoad.of("lightRouteContextDetail", logMap), LogOption.of(SerializerFeature.WriteMapNullValue));
        } else {
            LELog.debug(logger, null, () -> LogPayLoad.of("lightRouteContextDetail", logMap), LogOption.of(SerializerFeature.WriteMapNullValue));
        }
        syncOssService.syncInsertAndUploadOss2(logMap, () -> buildTossLog(context, facts));

    }

    private TOssLog buildTossLog(LightLendRouteContext context, Map<String, Object> facts) {
        TOssLog tOssLog = new TOssLog();
        try {
            tOssLog.setUid(context.getLendRouteReq().getUid());
            tOssLog.setType(context.getLendRouteReq().getLendRouteWay().name());
            tOssLog.setResult(Optional.ofNullable(context.getLendRouteResp()).map(LendRouteV3Resp::getAssetProductId).orElse(null));
            tOssLog.setCreateBy("lendengine");
            tOssLog.setUpdateBy("lendengine");
            tOssLog.setBizType(context.getLendRouteReq().getBizType());
        } catch (Exception e) {
            logger.warn("build oss object error.", e);
        }
        return tOssLog;
    }


    /**
     * 构建交易策略事实数据
     * 该方法用于将交易策略信息转换为事实数据，这些事实数据将用于交易策略的决策过程中。
     *
     * @param tradeStrategyInfo 交易策略信息，包含需要转换为事实数据的所有信息。
     * @param facts             用于收集构建好的事实数据的容器。
     */
    private void buildTradeStrategyFacts(LightTradeStrategyInfo tradeStrategyInfo, Map<String, Object> facts, String uid) {
        try {
            // 添加uid参数到facts中
            Object uidParam = facts.get(LendengineConstants.UID);
            if (Objects.isNull(uidParam)) {
                facts.put(LendengineConstants.UID, uid);
            }

            // 如果交易策略信息为空，则直接返回，不进行任何操作
            if (Objects.isNull(tradeStrategyInfo)) {
                return;
            }

            // 将交易策略信息中的扩展输入字段添加到事实数据容器中
            Map<String, Object> extInputField = tradeStrategyInfo.getExtInputField();
            if (MapUtils.isNotEmpty(extInputField)) {
                facts.putAll(extInputField);
                // 添加后清空交易策略信息中的扩展输入字段，避免重复使用
                tradeStrategyInfo.setExtInputField(null);
            }

            // 将交易策略信息转换为Map格式，并添加到事实数据容器中
            Map<String, Object> lightFacts = JSON.parseObject(JSON.toJSONString(tradeStrategyInfo), new TypeReference<Map<String, Object>>() {
            });
            facts.putAll(lightFacts);

            // 分期校验过滤逻辑迁入路由策略标识
            facts.put("stageBoundFilter", switchConfigService.lendMatchLimitSwitch(SwitchConfigService.STAGE_BOUND_FILTER, uid));

            // 非生产环境时，打印初始化轻资产交易路由上下文结果
            if (!EnvUtil.isProd()) {
                logger.info("初始化轻资产交易路由上下文结果{}", JSONObject.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect));
            }
        } catch (Exception e) {
            // 捕获异常，并记录日志
            logger.warn("初始化轻资产交易路由上下文异常!", e);
        }
    }


}
