package cn.caijiajia.lendengine.service.lend.light.v2.p001whitelist;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.MagicQueryConstants;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.bo.LightWhiteListSparklingResult;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.LightRouteUtil;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.common.constant.MagicQueryConstants.WHITE_LIST_ASSET_ID_KEY;
import static cn.caijiajia.lendengine.common.constant.MagicQueryConstants.WHITE_LIST_VERIFY_SCENE_KEY;
import static cn.caijiajia.lendengine.service.lend.light.LightRouteConstants.YES;
import static cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService.VERIFIED_SCENES;

/**
 * 轻资产路由白名单后置处理节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:11 上午
 */
@Slf4j
@Service
public class LightWlPostProcessService extends AbstractBizFlowLendService {

    @Autowired
    private LcConfigs lcConfigs;

    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Override
    public String getBizNodeName() {
        return "轻资产路由白名单后置处理节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext lightLendRouteContext) {
        try {
            return lightWhiteListMagicProcess(processContext, lightLendRouteContext);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("轻资产路由白名单后置处理节点-调用魔方流程异常", processContext));
            return createSuccessProcessResult();
        }
    }


    /**
     * 轻白名单Sp处理
     *
     * @param processContext        过程上下文
     * @param lightLendRouteContext 轻贷款路由上下文
     * @return 处理结果
     */
    private ProcessResult lightWhiteListSparklingProcess(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext lightLendRouteContext) {
        Map<String, Object> facts = processContext.getFacts();
        LELog.printByEnv(log, "sparkling output {}", JSON.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect));

        // 将事实数据转换为策略结果对象
        LightWhiteListSparklingResult sparklingResult = JSON.parseObject(JSON.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect), LightWhiteListSparklingResult.class);

        if (sparklingResult != null && StringUtils.equals(sparklingResult.getDecisionResult(), YES) && CollectionUtils.isNotEmpty(sparklingResult.getBankNameList())) {
            // 设置白名单策略结果
            lightLendRouteContext.getLightFundInfo().setWhiteListSparklingResult(sparklingResult);
            // 设置拒绝无名单
            lightLendRouteContext.getLightFundInfo().setRejectNoList(sparklingResult.getRejectNo());
            // 设置拒绝原因列表
            lightLendRouteContext.getLightFundInfo().setRejectReasonList(sparklingResult.getRejectReason());
            // 构建轻白名单策略结果
            buildLightWhiteListSparklingResult(processContext, lightLendRouteContext, sparklingResult);
        }

        // 返回成功处理结果
        return createSuccessProcessResult();
    }


    /**
     * 轻白名单魔方处理
     *
     * @param processContext        流程上下文
     * @param lightLendRouteContext 轻贷款路由上下文
     */
    public ProcessResult lightWhiteListMagicProcess(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext lightLendRouteContext) {
        // 通过魔方查询服务获取用户白名单数据
        String uid = lightLendRouteContext.getLendRouteReq().getUid();
        Map<String, Object> valueMap = featureQueryServiceDelegator.getFeatureValue(uid, MagicQueryConstants.MAGIC_QUERY_WHITE_LIST_KEY);
        if (valueMap != null && !valueMap.isEmpty()) {
            String verifyScene = String.valueOf(valueMap.get(WHITE_LIST_VERIFY_SCENE_KEY));
            String assetId = String.valueOf(valueMap.get(WHITE_LIST_ASSET_ID_KEY));
            // 如果用户数据的验证场景在白名单中且资产ID不为空
            if (Arrays.asList(VERIFIED_SCENES).contains(verifyScene) && StringUtils.isNotEmpty(assetId)) {
                LightWhiteListSparklingResult sparklingResult = new LightWhiteListSparklingResult();
                sparklingResult.setDecisionResult(YES);
                sparklingResult.setBankNameList(Lists.newArrayList(assetId));

                // 设置白名单策略结果
                lightLendRouteContext.getLightFundInfo().setWhiteListSparklingResult(sparklingResult);

                // 构建轻白名单策略结果
                buildLightWhiteListSparklingResult(processContext, lightLendRouteContext, sparklingResult);
            }
        }
        TraceMonitor.addStep(lightLendRouteContext.getLendRouteReq().getTraceSerial(), TraceNodeConstants.LIGHT_WHITE_LIST);
        return createSuccessProcessResult();
    }

    /**
     * 构建轻白名单策略结果
     *
     * @param processContext        过程上下文
     * @param lightLendRouteContext 轻贷款路由上下文
     * @param sparklingResult       策略耀结果
     */
    private void buildLightWhiteListSparklingResult(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext lightLendRouteContext, LightWhiteListSparklingResult sparklingResult) {
        // 设置白名单flag
        processContext.getFacts().put(BizFlowConstants.WHITE_LIST_NOT_EMPTY, true);

        // 构建轻排序策略上下文
        LightRouteUtil.buildLightSortSparklingContext(lightLendRouteContext, LightFundRouteStepEnum.WHITE_LIST, sparklingResult.getBankNameList(), lightLendRouteContext.getLendRouteReq().getAllowPreLoan(), false);

        // 获取资金合作伙伴列表
        List<FundsPartner> fundsPartners = lcConfigs.getFundsPartnerConfig().values().stream()
                .filter(fundsPartner -> AssetAttributeEnum.LIGNT_ASSET.getCode().equals(fundsPartner.getAssetsAttribute()))
                .filter(FundsPartner::isTotalSwitch)
                .collect(Collectors.toList());

        // 设置原始可用资产ID和银行映射
        lightLendRouteContext.setOriginAvailableAssetIdAndBankMapping(fundsPartners.stream()
                .filter(fundsPartner -> sparklingResult.getBankNameList().contains(fundsPartner.getAssetId()))
                .collect(Collectors.toMap(FundsPartner::getAssetId, Function.identity(), (x1, x2) -> x2)));
    }
}
