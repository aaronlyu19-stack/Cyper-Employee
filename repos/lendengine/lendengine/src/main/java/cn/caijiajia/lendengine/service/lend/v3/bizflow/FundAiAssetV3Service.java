package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.util.ValueAnalysisUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.URLConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FundAiAssetV3Service extends BizFlowLendService {
    Logger log = LoggerFactory.getLogger(FundAiAssetV3Service.class);


    @Autowired
    HttpClientServiceTemplate httpClientServiceTemplate;


    private String buildReqJson(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, Object> map = Maps.newHashMap();
        map.put(LendRouteV3Constants.ASSET_BANK_LIST, processContext.getFacts().get(LendRouteV3Constants.YI_DUN_STRATEGY_BANK_LIST_KEY));
        map.put(LendRouteV3Constants.WILL_LEND_AMOUNT, context.getLendRouteBoV3().getLendAmount());
        Map<String, String> customerMap = Maps.newHashMap();
        Map<String, String> successRateMap = Maps.newHashMap();
        Map<String, String> modelScoreMap = Maps.newHashMap();
        Map<String, String> lendTotalMap = Maps.newHashMap();
        Map<String, String> tcSetMap = Maps.newHashMap();
        Map<String, String> assetWeightMap = Maps.newHashMap();

        context.getFundInfoV3().getSparkEntityMap().forEach((k, v) -> {
            customerMap.put(k, v.getAssetIdUsr());
            successRateMap.put(k, v.getSuccessRate());
            modelScoreMap.put(k, v.getAssetIdScore());
            lendTotalMap.put(k, v.getTcRealValue());
            tcSetMap.put(k, v.getTcSetValue());
            assetWeightMap.put(k, v.getAssetIdWeight());
        });

        map.put(LendRouteV3Constants.ASSET_BANK_USR_LIST, customerMap);
        map.put(LendRouteV3Constants.ASSET_BANK_PASS_RATE, successRateMap);
        map.put(LendRouteV3Constants.ASSET_BANK_MODEL_SCORE, modelScoreMap);
        map.put(LendRouteV3Constants.ASSET_BANK_LENT_AMOUNT, lendTotalMap);
        map.put(LendRouteV3Constants.ASSET_BANK_MAX_AMOUNT, tcSetMap);
        map.put(LendRouteV3Constants.ASSET_BANK_WEIGHT, assetWeightMap);
        map.put(LendRouteV3Service.LEND_ROUTE_BIZ_KEY, ValueAnalysisUtils.warnForEmpty(
                BizFlowContextUtils.getFactString(processContext, LendRouteV3Service.LEND_ROUTE_BIZ_KEY).orElse(null),
                LendRouteV3Service.LEND_ROUTE_BIZ_KEY
        ));

        return JSON.toJSONString(map, SerializerFeature.WriteMapNullValue);
    }

    @Override
    public String getBizNodeName() {
        return "AI资方";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        String modelResult = null;
        String req = null;
        try {
            req = buildReqJson(processContext, context);
            modelResult = httpClientServiceTemplate.doPostJson(URLConstants.VN_SMART_SERVICE, URLConstants.VN_SMART_SERVICE_URI, req, null, null);
            if (StringUtils.isBlank(modelResult)) {
                processContext.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_REJECT);
                return createSuccessProcessResult();
            }
            JSONObject jsonObject = JSON.parseObject(modelResult, JSONObject.class);
            String assetId = jsonObject.getString(LendRouteV3Constants.RESULT);
            Object detail = jsonObject.get(LendRouteV3Constants.DETAIL);
            if (StringUtils.isBlank(assetId)) {
                processContext.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_REJECT);
                return createSuccessProcessResult();
            }
            processContext.getFacts().put(LendRouteV3Constants.YI_DUN_ROUTE_RESULT, assetId);
            processContext.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT);
            context.getFundInfoV3().setAiVmDetail(detail);

        } catch (Exception e) {
            String finalModelResult = modelResult;
            String finalReq = req;
            LELog.warn(log, e, () -> LogPayLoad.of("ai资方获取异常", finalModelResult, finalReq));
            processContext.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_REJECT);
            logWarn(LendRouteV3Constants.LOG_MONITOR_FINAL_MODEL_SCORE_V3, ErrorRspCode.V3_AFTER_MD_ERROR_ASSET_ID.getMsg(), context);
        }
        return createSuccessProcessResult();
    }

}
