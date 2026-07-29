package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.HeavyToLightSparkingResultEntity;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.lendengine.common.bo.HeavyToLightSparkingResultEntity.LIGHT_ROUTE_BOTTOM_RESULT_TRUE_TAG;

/**
 * 轻资产路由策略后置节点
 * 处理策略输出项，根据decisionResult和assetId是否为空判断设置重跳轻标识
 * 重跳轻为false，直接将策略结果封装时记录的错误信息抛出
 *
 * @author fuxiaofei
 * at 2022/5/16 10:40 上午
 */
@Slf4j
@Service
public class PostLightRouteBottomService extends BizFlowLendService {


    public static final String OUT_PUT_KEY = "OUTPUT";

    @Autowired
    private FundConfigUtilService fundConfigUtilService;

    @Override
    public String getBizNodeName() {
        return "轻资产路由策略后置节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 lendRouteContextV3) {
        processResultAndHeavyToLightTag(processContext, lendRouteContextV3);
        return createSuccessProcessResult();
    }

    private void processResultAndHeavyToLightTag(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        // 1. 获取结果，判断是否路由出结果
        Map<String, Object> facts = processContext.getFacts();
        HeavyToLightSparkingResultEntity result = Optional.ofNullable(facts.get(OUT_PUT_KEY)).map(x -> JSON.parseObject(JSON.toJSONString(x), HeavyToLightSparkingResultEntity.class))
                .orElse(null);
        LendRouteV3Resp lendRouteV3Resp = context.getLendRouteV3Resp();
        // 2. 解析结果，判断是否需要重转轻
        if (result == null || !StringUtils.equals(LIGHT_ROUTE_BOTTOM_RESULT_TRUE_TAG, result.getDecisionResult())) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_ASSET_V3, ErrorRspCode.LIGHT_OUT_ROUTE_EMPTY.getMsg(), context);

            BizFlowExceptionUtil.throwException(lendRouteV3Resp.getRespCode(),
                    lendRouteV3Resp.getRespMsg());
        }
        String assetId = result.getAssetId();
        String bank = context.getFundInfoV3().getAssetIdWithBankDict().get(assetId);
        if (StringUtils.isEmpty(bank) || !fundConfigUtilService.isLightAssetBank(bank)) {
            LELog.warn(log, null, () -> ErrorRspCode.LIGHT_OUT_ROUTE_EMPTY.getMsg() + " : " + assetId);
            BizFlowExceptionUtil.throwException(lendRouteV3Resp.getRespCode(),
                    lendRouteV3Resp.getRespMsg());
        }
        context.getFundInfoV3().setBank(bank);
        context.getFundInfoV3().setAssetId(assetId);
        lendRouteV3Resp.setRespMsg(null);
        lendRouteV3Resp.setAssetBank(bank);
        lendRouteV3Resp.setAssetProductId(assetId);
        lendRouteV3Resp.setHeavyToLight(true);
    }

}
