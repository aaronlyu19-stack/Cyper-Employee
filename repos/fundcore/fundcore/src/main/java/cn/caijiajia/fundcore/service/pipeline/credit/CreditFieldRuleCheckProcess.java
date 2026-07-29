package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.precheck.CreditCheckRuleBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.check.CreditFieldRuleEvaluator;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_APPLY_STATUS;

/**
 * 配置驱动的授信字段规则前置校验节点。
 *
 * <p>用法：在业务流图中把本节点（{@code creditFieldRuleCheckProcess}）插入到「授信检查」之前。
 * 是否对某资方生效由 sparkling 流图是否插了节点 + Apollo 配置
 * {@code fundcore_credit_field_rule_check_config} 是否有该 bank 的规则决定，
 * 代码层不做 bank 白名单。</p>
 *
 * <p>失败处理：不抛异常（避免业务流引擎按 retry=99999 配置卡死），通过设置
 * {@code creditApplyStatus=FAIL} + {@code lendResult/creditResult.status=FAIL}
 * + {@code rejectPhase=CREDIT_FAILED_IN}，让下游条件分支自然走「放款失败」。</p>
 *
 * <p>所有失败规则的 errorMsg 会拼接到 retMsg 里，运营查问题时一次性看到所有缺失字段。</p>
 */
@Slf4j
@Component
public class CreditFieldRuleCheckProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private CreditFieldRuleEvaluator evaluator;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();
        List<CreditCheckRuleBo> rules = Optional.ofNullable(configs.getCreditFieldRuleCheckConfig())
                .map(cfg -> cfg.get(bank))
                .orElse(null);
        if (CollectionUtils.isEmpty(rules)) {
            return next();
        }

        String assetId = Optional.ofNullable(lendTransBo.getLendForm()).map(form -> form.getAssetId()).orElse(null);
        JSONObject dataJson = Optional.ofNullable(lendTransBo.getDataJson()).orElseGet(JSONObject::new);

        CreditFieldRuleEvaluator.RuleFailContext ctx = new CreditFieldRuleEvaluator.RuleFailContext();
        for (CreditCheckRuleBo rule : rules) {
            if (!matchAssetId(rule, assetId)) {
                continue;
            }
            evaluator.evaluate(rule, dataJson, ctx);
        }

        if (!ctx.isEmpty()) {
            log.warn("CreditFieldRuleCheckProcess 校验未通过,bank={},stageOrderNo={},msg={}",
                    bank, lendTransBo.getStageOrderNo(), ctx.message());
            doFail(processContext, lendTransBo, ctx.message());
        }
        return next();
    }

    private boolean matchAssetId(CreditCheckRuleBo rule, String assetId) {
        Set<String> apply = rule.getApplyAssetIds();
        return CollectionUtils.isEmpty(apply) || (assetId != null && apply.contains(assetId));
    }

    private void doFail(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo, String retMsg) {
        // fact 是后续条件分支跳转的唯一依赖, 优先写入, 即便后面字段写入异常也不破坏流图走向
        processContext.addFact(FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL.name());

        LendProcessParam process = lendTransBo.getLendProcess();
        if (process == null) {
            log.warn("CreditFieldRuleCheckProcess doFail 时 lendProcess 为空, 跳过结果对象写入, stageOrderNo={}",
                    lendTransBo.getStageOrderNo());
            return;
        }

        String uid = Optional.ofNullable(lendTransBo.getLendForm()).map(form -> form.getUid()).orElse(null);
        String orderNo = lendTransBo.getStageOrderNo();

        process.setCreditResult(CreditApplyResult.builder()
                .uid(uid).bank(lendTransBo.getBank())
                .status(StatusEnum.FAIL)
                .retMsg(retMsg)
                .build());

        if (process.getLendResult() == null) {
            process.setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL).orderNo(orderNo).retMsg(retMsg)
                    .build());
        }
        lendTransBo.setRejectPhase(RejectPhaseEnum.CREDIT_FAILED_IN.name());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
