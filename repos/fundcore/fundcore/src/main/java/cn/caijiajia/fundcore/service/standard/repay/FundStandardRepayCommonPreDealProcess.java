package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.service.standard.common.FundDarkPeriodProcess;
import cn.caijiajia.jasmine.RateLimiterClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Map;
import java.util.Optional;

/**
 *
 * @author: 黄昊
 * @date: 2026/3/12 11:12
 * @description: 还款标准流程-还款申请提交前序统一处理类
 */
@Service
@Slf4j
public class FundStandardRepayCommonPreDealProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundStandardRepayCheckProcess fundStandardRepayCheckProcess;

    @Autowired
    private FundStandardRepayApplyNoGenerateProcess fundStandardRepayApplyNoGenerateProcess;

    @Autowired
    private IRepayService repayService;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private RateLimiterClient rateLimiterClient;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private FundDarkPeriodProcess fundDarkPeriodProcess;

    @Autowired
    private FundStandardOutRepayTrialProcess fundStandardOutRepayTrialProcess;

    private static final String PRE_DEAL_RESULT = "preDealResult";

    private static final String OUT_PUT = "OUTPUT";
    /**
     * 还款申请提交前序处理主流程
     * <p>
     * 按照以下步骤依次执行，任一步骤失败则标记前序处理失败并提前返回：
     * 1. 解析sparkling策略输出
     * 2. 还款基本校验
     * 3. 还款取数（根据策略获取业务数据）
     * 4. 跨天还款校验
     * 5. 还款流水号生成
     * 6. 还款限流
     * 7. 还款黑暗期校验
     * 8. 还款试算（按需）
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        Map<String, Object> facts = processContext.getFacts();

        try {
            // 1. 解析sparkling策略输出：从facts中取出策略返回值并封装到上下文
            SparklingStrategyOutBo sparklingStrategyOutBo = Optional.ofNullable(facts.get(OUT_PUT))
                    .map(out -> JSON.parseObject(JSON.toJSONString(out), SparklingStrategyOutBo.class))
                    .orElse(null);
            if (ObjectUtils.isEmpty(sparklingStrategyOutBo)) {
                return buildFailResult(facts, "sparkling策略输出为空");
            }
            repayTransBo.setSparklingStrategyOutBo(sparklingStrategyOutBo);

            // 2. 还款基本校验：校验还款前置条件（如还款状态、金额等）
            fundStandardRepayCheckProcess.dealRepayCheck(processContext, repayTransBo);
            if (isRepayCheckFailed(facts)) {
                return buildFailResult(facts, "还款基本校验不通过");
            }

            // 3. 还款取数：根据策略配置从各数据源获取还款所需业务数据
            if (!obtainRepayData(repayTransBo)) {
                return buildFailResult(facts, "还款取数失败");
            }

            // 4. 跨天还款校验：防止流程跨天执行导致的数据不一致
            if (bfFlowService.checkBizFlowStrideDay(repayTransBo.getBizSerial())) {
                repayTransBo.setRepayResult(RepayResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg("跨天还款，还款失败")
                        .build());
                return buildFailResult(facts, "跨天还款校验不通过");
            }

            // 5. 还款流水号生成
            if (!generateRepayApplyNo(repayTransBo)) {
                return buildFailResult(facts, "还款流水号生成失败");
            }

            // 6. 还款限流：按业务场景+资方维度进行限流控制
            if (isRateLimited(repayTransBo)) {
                return buildFailResult(facts, "还款限流拦截");
            }

            // 7. 还款黑暗期校验：检查当前资方是否处于黑暗期
            if (isDarkPeriodBlocked(processContext, repayTransBo)) {
                return buildFailResult(facts, "黑暗期拦截");
            }

            // 8. 还款试算（按需）
            if (isRepayTrialRequired(facts)) {
                ProcessResult trialResult = fundStandardOutRepayTrialProcess.commonRepayTrialCheck(processContext, repayTransBo);
                if (isTrialFailed(trialResult, facts)) {
                    return buildFailResult(facts, "试算失败");
                }
            }
        } catch (Exception e) {
            log.error("还款申请提交前序处理异常, bizSerial={}", repayTransBo.getBizSerial(), e);
            return buildFailResult(facts, "还款申请提交前序处理异常");
        }

        facts.put(PRE_DEAL_RESULT, StatusEnum.SUCCESS.name());
        return createSuccessProcessResult();
    }

    // ================================ 私有方法 ================================

    /**
     * 判断还款基本校验是否失败
     */
    private boolean isRepayCheckFailed(Map<String, Object> facts) {
        return StatusEnum.FAIL.name().equals(String.valueOf(facts.get(DecisionInputConstant.FACT_REPAY_CHECK)));
    }

    /**
     * 根据策略配置获取还款业务数据，并合并到RepayTransBo中
     *
     * @return true-取数成功，false-取数失败
     */
    private boolean obtainRepayData(RepayTransBo repayTransBo) {
        try {
            JSONObject dataJson = repayService.obtainDataByStrategy(repayTransBo);
            if (dataJson == null || dataJson.isEmpty()) {
                log.warn("还款取数结果为空, bizSerial={}", repayTransBo.getBizSerial());
                return false;
            }
            if (repayTransBo.getDataJson() == null) {
                repayTransBo.setDataJson(dataJson);
            } else {
                repayTransBo.getDataJson().putAll(dataJson);
            }
            return true;
        } catch (Exception e) {
            log.error("还款取数异常, bizSerial={}", repayTransBo.getBizSerial(), e);
            return false;
        }
    }

    /**
     * 生成还款流水号
     *
     * @return true-生成成功，false-生成失败
     */
    private boolean generateRepayApplyNo(RepayTransBo repayTransBo) {
        try {
            fundStandardRepayApplyNoGenerateProcess.createRepayApplyNo(repayTransBo);
            return true;
        } catch (Exception e) {
            log.error("还款流水号生成异常, bizSerial={}", repayTransBo.getBizSerial(), e);
            return false;
        }
    }

    /**
     * 按业务场景+资方维度进行限流判断
     *
     * @return true-被限流拦截，false-未限流
     */
    private boolean isRateLimited(RepayTransBo repayTransBo) {
        String limitRateKey = Optional.ofNullable(configs.getLimitRateByScene())
                .map(sceneMap -> sceneMap.get(repayTransBo.getBizSupport().name()))
                .map(limitMap -> limitMap.get(repayTransBo.getBank()))
                .orElse(null);
        return limitRateKey != null && !rateLimiterClient.acquire(limitRateKey);
    }

    /**
     * 黑暗期校验：包含黑暗期状态判断和黑暗期后限流判断
     * <p>
     * 非轻资产的授信业务，黑暗期配置使用放款的黑暗期
     *
     * @return true-被黑暗期拦截，false-未拦截
     */
    private boolean isDarkPeriodBlocked(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        // 确定黑暗期业务类型：非轻资产授信走放款的黑暗期配置
        String bizType = repayTransBo.getBizSupport().name();
        if (BizSupportEnum.CREDIT.name().equals(bizType) && !fundConfigService.ifLightAsset(repayTransBo.getBank())) {
            bizType = BizSupportEnum.LEND.name();
        }

        // 黑暗期状态判断（白名单用户不受限）
        boolean darkness = configurationService.isDarkness(repayTransBo.getBank(), repayTransBo.getAssetId(), bizType);
        if (darkness && !fundDarkPeriodProcess.isUnLimitedDarkPeriodByUid(repayTransBo.getDarkCheckExtInfoMap())) {
            return true;
        }

        // 黑暗期后限流判断
        return fundDarkPeriodProcess.checkDarkLimit(processContext.getFacts(), repayTransBo);
    }

    /**
     * 判断是否需要进行还款试算
     */
    private boolean isRepayTrialRequired(Map<String, Object> facts) {
        return YesNoEnum.YES.name().equals(String.valueOf(facts.get(DecisionInputConstant.FACT_NEED_REPAY_TRIAL)));
    }

    /**
     * 判断试算是否失败：流程返回成功状态（表示走了试算拦截路径）或还款校验标记为失败
     */
    private boolean isTrialFailed(ProcessResult trialResult, Map<String, Object> facts) {
        boolean trialProcessCompleted = trialResult != null
                && trialResult.getProcessExecStatus() != null
                && !BizFlowStatus.SUCCESS.name().equals(trialResult.getProcessExecStatus().name());
        boolean repayCheckFailed = StatusEnum.FAIL.name().equals(
                String.valueOf(facts.get(DecisionInputConstant.FACT_REPAY_CHECK)));
        return trialProcessCompleted || repayCheckFailed;
    }

    /**
     * 构建前序处理失败结果：标记失败状态并返回流程成功（由下游节点根据状态判断）
     *
     * @param failReason 失败原因（用于日志）
     */
    private ProcessResult buildFailResult(Map<String, Object> facts, String failReason) {
        log.warn("还款前序处理失败: {}", failReason);
        facts.put(PRE_DEAL_RESULT, StatusEnum.FAIL.name());
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
