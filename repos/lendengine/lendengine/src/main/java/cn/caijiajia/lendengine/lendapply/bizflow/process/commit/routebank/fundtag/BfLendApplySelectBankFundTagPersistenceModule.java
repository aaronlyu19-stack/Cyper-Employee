package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.fundtag;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.FundModeSplResultBo;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 资方打标策略调用结果解析
 *
 * @author 付晓飞
 * @date 2023/6/27 6:09 下午
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_SELECT_BANK_FUND_TAG_PERSISTENCE)
public class BfLendApplySelectBankFundTagPersistenceModule extends AbstractLendApplyCommitBizFlowService {

    private final String fundModelKey = "fundModel";

    @Autowired
    private Configs configs;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        try {
            // 获取资方打标策略执行结果
            Object output = processContext.getFacts().get("OUTPUT");
            Map<String, Object> outputMap = Objects.nonNull(output) ? JSON.parseObject(JSON.toJSONString(output)) : Maps.newHashMap();
            Object fundModel = outputMap.get(fundModelKey);
            List<FundModeSplResultBo.FundTagResult> fundTagResultList = Objects.nonNull(fundModel) ? JSON.parseArray(JSON.toJSONString(fundModel), FundModeSplResultBo.FundTagResult.class) : new ArrayList<>();
            FundModeSplResultBo fundModeSplResultBo = new FundModeSplResultBo();
            fundModeSplResultBo.setFundTagResults(fundTagResultList);
            buildFundTag(context, fundModeSplResultBo);
            log.info("路由资方资金打标持久化：{}，uid：{}", JSON.toJSONString(fundModeSplResultBo), context.getInput().getUid());
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("路由资方资金打标持久化", context.getInput().getUid()));
        }
        return createSuccessProcessResult();
    }

    /**
     * 构建资金标签的facts
     *
     * @param context             上下文
     * @param fundModeSplResultBo 打标策略输出结果
     */
    private void buildFundTag(LendApplyCommitContext context, FundModeSplResultBo fundModeSplResultBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = context.getLendApplyBo().fetchLendRecordDataBo();
        String assetId = lendRecordDataBo.getAssetId();
        String fundTags = "";
        // 获取打标策略输出的结果，找到与排序策略吐出的资方相同的资方标签
        if (fundModeSplResultBo != null && CollectionUtils.isNotEmpty(fundModeSplResultBo.getFundTagResults())) {
            for (FundModeSplResultBo.FundTagResult fundTagResult : fundModeSplResultBo.getFundTagResults()) {
                if (fundTagResult != null && StringUtils.equals(fundTagResult.getCutLineAssetId(), assetId)
                        && StringUtils.isNotBlank(FundLendModeEnum.formatTags(fundTagResult.getFundTags()))) {
                    // 使用打标策略的标签
                    fundTags = FundLendModeEnum.formatTags(fundTagResult.getFundTags());
                }
            }
        }
        if (StringUtils.isBlank(fundTags)) {
            fundTags = fundConfigService.buildDefaultFundLendMode(lendRecordDataBo.getBank(), assetId);
        }
        context.getLendApplyBo().setFundLendMode(fundTags);
    }

}
