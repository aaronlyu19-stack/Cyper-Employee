package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.SparkingFundEntity;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendConcurrentService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.URLConstants;
import cn.caijiajia.mirrorbase.enums.ModelExecuteStatusEnum;
import cn.caijiajia.mirrorbase.req.ModelExecuteReq;
import cn.caijiajia.mirrorbase.resp.ModelExecuteResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Service
public class FundModelScoreV3Service extends BizFlowLendService {
    Logger log = LoggerFactory.getLogger(FundModelScoreV3Service.class);


    @Autowired
    LendConcurrentService lendConcurrentService;
    @Autowired
    HttpClientServiceTemplate httpClientServiceTemplate;
    @Autowired
    @Qualifier("wnRouterThreadPoolTaskExecutor")
    ThreadPoolTaskExecutor executor;
    @Autowired
    TcInputMySqlSalveService tcInputMySqlSalveService;


    @Override
    public String getBizNodeName() {
        return "模型分调用节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, SparkingFundEntity> map = context.getFundInfoV3().getSparkEntityMap();
        Map<String, Function<LendRouteContextV3, ?>> functions = Maps.newHashMap();
        map.forEach((k, v) -> {
            if (StringUtils.isNotEmpty(v.getAssetIdModelKey())) {
                functions.put(k, c -> invokeModelNode(buildModelExecuteReq(c, v)));
            }
        });
        Map<String, Object> modelScoresMap = lendConcurrentService.executeTask(context, functions, executor);
        if (MapUtils.isEmpty(modelScoresMap)) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_SPARKING_MODEL_SCORE_V3, ErrorRspCode.ASSET_SPARKING_FUND_SCORE_EMPTY.getMsg(), context);
            //BizFlowExceptionUtil.throwException(context, ErrorRspCode.ASSET_SPARKING_FUND_SCORE_EMPTY);
        }
        if (MapUtils.isNotEmpty(modelScoresMap) && modelScoresMap.size() == 1) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_SPARKING_MODEL_SCORE_V3, ErrorRspCode.ASSET_SPARKING_FUND_SCORE_LEFT1.getMsg(), context);
        }
        context.getFundInfoV3().getSparkEntityMap()
                .forEach((k, v) -> v.setAssetIdScore(Optional.ofNullable(MapUtils.getString(modelScoresMap, k)).map(String::valueOf).orElse("0")));
        return createSuccessProcessResult();
    }

    private Object invokeModelNode(ModelExecuteReq req) {
        String modelResult = httpClientServiceTemplate.doPostJson(URLConstants.MODEL_SERVICE_ID, URLConstants.MODEL_SERVICE_URI, JSON.toJSONString(req), null, null);
        ModelExecuteResp resp = JSON.parseObject(modelResult, ModelExecuteResp.class);
        //根据模型返回状态做逻辑处理
        if (resp.getStatus().equals(ModelExecuteStatusEnum.SUCCESS)) {
            // sonar SonarLint: Invoke method(s) only conditionally.
            String v = JSON.toJSONString(resp);
            log.info("模型返回{}", v);
            Map<String, Object> map = Maps.newHashMap();
            map.put(String.valueOf(req.getInputParams().get("assetId")), resp.getResult());
            return map;
        } else {
            //SonarLint: Invoke method(s) only conditionally.
            String v = JSON.toJSONString(resp);
            log.info("模型执行异常:{}", v);
            return Maps.newHashMap();
        }
    }


    private ModelExecuteReq buildModelExecuteReq(LendRouteContextV3 lendRouteContextV3, SparkingFundEntity sparkingEntity) {
        Map<String, Object> inputParams = Maps.newHashMap();
        inputParams.put("uid", lendRouteContextV3.getLendRouteBoV3().getUid());
        inputParams.put("assetId", sparkingEntity.getAssetIdName());
        return ModelExecuteReq.builder().modelKey(sparkingEntity.getAssetIdModelKey()).bizId(lendRouteContextV3.getLendRouteBoV3().getUid()).inputParams(inputParams).build();
    }


}
