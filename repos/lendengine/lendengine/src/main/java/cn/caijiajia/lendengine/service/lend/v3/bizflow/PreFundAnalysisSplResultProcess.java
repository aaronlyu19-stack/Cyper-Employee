package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.FundModeSplResultBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.LendNodeName;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.lendengine.service.lend.v3.bizflow
 * @BelongsProject: lendengine-boot
 * @Description：资方打标策略调用结果解析
 * @date 3/10/23 10:53 AM
 * @Version 1.0
 */
@Service
@Slf4j
public class PreFundAnalysisSplResultProcess extends BizFlowLendService {

    private final String fundModelKey = "fundModel";
    private final String fundTagKeySuffix = "FundTags";
    private final String recommendAssetIdKey = "recommendAssetId";

    @Override
    public String getBizNodeName() {
        return "资方打标策略调用结果解析节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 lendRouteContextV3) {
        try {
            // 获取资方打标策略执行结果
            Object output = processContext.getFacts().get("OUTPUT");
            Map<String, Object> outputMap = Objects.nonNull(output) ? JSON.parseObject(JSON.toJSONString(output)) : Maps.newHashMap();
            Object fundModel = outputMap.get(fundModelKey);
            List<FundModeSplResultBo.FundTagResult> fundTagResultList = Objects.nonNull(fundModel) ? JSON.parseArray(JSON.toJSONString(fundModel), FundModeSplResultBo.FundTagResult.class) : new ArrayList<>();
            FundModeSplResultBo fundModeSplResultBo = new FundModeSplResultBo();
            fundModeSplResultBo.setFundTagResults(fundTagResultList);
            fundModeSplResultBo.setRecommendAssetId(Optional.ofNullable(outputMap.get(recommendAssetIdKey)).map(String::valueOf).orElse(null));
            lendRouteContextV3.getFundInfoV3().setFundModeSplResultBo(fundModeSplResultBo);
            buildFundTagFacts(processContext, fundModeSplResultBo);
            log.info("资方打标策略参数组装节点结果获取：{}", JSON.toJSONString(fundModeSplResultBo), lendRouteContextV3.getLendRouteBoV3().getUid());
            KafkaTrackUtil.sendCostTimeNode(lendRouteContextV3.getLendRouteBoV3().getCostTrackBizId(),
                    LendNodeName.DO_MARKING_NODE, lendRouteContextV3.getLendRouteBoV3());
            KafkaTrackUtil.startNode(lendRouteContextV3.getLendRouteBoV3().getCostTrackBizId(), LendNodeName.DO_SORT_NODE);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("资方打标策略参数组装节点结果获取异常", lendRouteContextV3.getLendRouteBoV3().getUid()));
        }
        return createSuccessProcessResult();
    }

    /**
     * 构建资金标签的facts
     *
     * @param processContext
     */
    private void buildFundTagFacts(ProcessContext<LendRouteContextV3> processContext, FundModeSplResultBo fundModeSplResultBo) {
        if (StringUtils.isNotBlank(fundModeSplResultBo.getRecommendAssetId())) {
            // 推荐资方
            processContext.getFacts().put(recommendAssetIdKey, fundModeSplResultBo.getRecommendAssetId());
        }
        if (CollectionUtils.isNotEmpty(fundModeSplResultBo.getFundTagResults())) {
            // 资金tags
            fundModeSplResultBo.getFundTagResults().forEach(x -> {
                if (StringUtils.isNotBlank(x.getCutLineAssetId()) && StringUtils.isNotBlank(x.getFundTags())) {
                    processContext.getFacts().put(x.getCutLineAssetId() + fundTagKeySuffix, x.getFundTags());
                }
            });
        }
    }

}
