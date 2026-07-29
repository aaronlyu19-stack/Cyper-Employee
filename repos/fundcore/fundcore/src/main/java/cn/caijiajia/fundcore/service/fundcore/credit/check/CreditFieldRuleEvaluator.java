package cn.caijiajia.fundcore.service.fundcore.credit.check;

import cn.caijiajia.fundcore.bo.credit.precheck.CreditCheckRuleBo;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 配置驱动的授信字段校验规则求值器
 *
 * <p>支持叶子规则（NOT_BLANK / STRING_LENGTH_GT 等）和组合规则（ANY_OF / ALL_OF）递归求值。
 * 失败时通过 {@link RuleFailContext} 收集所有失败规则的 errorMsg，便于运营一次性看到所有缺失字段。</p>
 */
@Slf4j
@Service
public class CreditFieldRuleEvaluator {

    private static final SpelExpressionParser SPEL_PARSER = new SpelExpressionParser();

    /** 正则编译结果缓存, 避免授信高频路径下重复编译相同正则 */
    private static final Map<String, Pattern> PATTERN_CACHE = new ConcurrentHashMap<>();

    /** SPEL 表达式解析结果缓存 */
    private static final Map<String, Expression> EXPR_CACHE = new ConcurrentHashMap<>();

    /**
     * 求值单条规则
     *
     * @param rule 规则
     * @param data 输入数据（一般是 lendTransBo.dataJson）
     * @param ctx  失败收集上下文（首层调用传 new RuleFailContext()）
     * @return true=通过, false=失败
     */
    public boolean evaluate(CreditCheckRuleBo rule, JSONObject data, RuleFailContext ctx) {
        if (rule == null || rule.getType() == null) {
            return true;
        }
        try {
            switch (rule.getType()) {
                case ANY_OF:
                    return evaluateAnyOf(rule, data, ctx);
                case ALL_OF:
                    return evaluateAllOf(rule, data, ctx);
                case NOT_BLANK:
                    return checkLeaf(StringUtils.isNotBlank(readString(data, rule.getField())), rule, ctx);
                case STRING_LENGTH_GT: {
                    String v = readString(data, rule.getField());
                    return checkLeaf(v != null && v.length() > thresholdInt(rule.getThreshold()), rule, ctx);
                }
                case STRING_LENGTH_GTE: {
                    String v = readString(data, rule.getField());
                    return checkLeaf(v != null && v.length() >= thresholdInt(rule.getThreshold()), rule, ctx);
                }
                case REGEX_MATCH: {
                    if (rule.getThreshold() == null) {
                        return checkLeaf(false, rule, ctx);
                    }
                    String v = readString(data, rule.getField());
                    Pattern pattern = PATTERN_CACHE.computeIfAbsent(String.valueOf(rule.getThreshold()), Pattern::compile);
                    return checkLeaf(v != null && pattern.matcher(v).matches(), rule, ctx);
                }
                case IN_SET: {
                    String v = readString(data, rule.getField());
                    boolean pass = (rule.getThreshold() instanceof List) && ((List<?>) rule.getThreshold()).contains(v);
                    return checkLeaf(pass, rule, ctx);
                }
                case SPEL_EXPR: {
                    if (StringUtils.isBlank(rule.getExpr())) {
                        return checkLeaf(false, rule, ctx);
                    }
                    // 用 SimpleEvaluationContext 禁用类型引用 / 构造调用 / Bean 引用, 防止配置侧 RCE.
                    // dataJson 通过 #data 变量访问, 表达式建议用 indexer 形式: #data['idAddress']
                    Expression expression = EXPR_CACHE.computeIfAbsent(rule.getExpr(), SPEL_PARSER::parseExpression);
                    EvaluationContext spelCtx = SimpleEvaluationContext.forReadOnlyDataBinding().build();
                    spelCtx.setVariable("data", data);
                    Boolean pass = expression.getValue(spelCtx, Boolean.class);
                    return checkLeaf(Boolean.TRUE.equals(pass), rule, ctx);
                }
                default:
                    return true;
            }
        } catch (Exception e) {
            log.warn("CreditFieldRuleEvaluator 求值异常,type={},field={}", rule.getType(), rule.getField(), e);
            ctx.record(StringUtils.defaultIfBlank(rule.getErrorMsg(), "规则求值异常"));
            return false;
        }
    }

    private boolean evaluateAnyOf(CreditCheckRuleBo rule, JSONObject data, RuleFailContext ctx) {
        List<CreditCheckRuleBo> children = rule.getChildren();
        if (children == null || children.isEmpty()) {
            return true;
        }
        RuleFailContext childCtx = new RuleFailContext();
        for (CreditCheckRuleBo child : children) {
            if (evaluate(child, data, childCtx)) {
                return true;
            }
        }
        String msg = StringUtils.defaultIfBlank(rule.getErrorMsg(), "ANY_OF 全部子规则未通过: " + childCtx.message());
        ctx.record(msg);
        return false;
    }

    private boolean evaluateAllOf(CreditCheckRuleBo rule, JSONObject data, RuleFailContext ctx) {
        List<CreditCheckRuleBo> children = rule.getChildren();
        if (children == null || children.isEmpty()) {
            return true;
        }
        boolean allPass = true;
        for (CreditCheckRuleBo child : children) {
            if (!evaluate(child, data, ctx)) {
                allPass = false;
            }
        }
        return allPass;
    }

    private boolean checkLeaf(boolean pass, CreditCheckRuleBo rule, RuleFailContext ctx) {
        if (!pass) {
            ctx.record(rule.getErrorMsg());
        }
        return pass;
    }

    private String readString(JSONObject data, String field) {
        if (data == null || StringUtils.isBlank(field)) {
            return null;
        }
        // 以 $ 开头视为 JSONPath，否则按顶层字段名读
        if (field.startsWith("$")) {
            Object v = JSONPath.eval(data, field);
            return v == null ? null : v.toString();
        }
        Object v = data.get(field);
        return v == null ? null : v.toString();
    }

    private int thresholdInt(Object threshold) {
        if (threshold instanceof Number) {
            return ((Number) threshold).intValue();
        }
        if (threshold instanceof String) {
            try {
                return Integer.parseInt((String) threshold);
            } catch (NumberFormatException ignore) {
                return 0;
            }
        }
        return 0;
    }

    /** 收集失败规则的错误信息 */
    public static class RuleFailContext {
        private final StringBuilder buf = new StringBuilder();

        public void record(String msg) {
            if (StringUtils.isBlank(msg)) {
                return;
            }
            if (buf.length() > 0) {
                buf.append("; ");
            }
            buf.append(msg);
        }

        public String message() {
            return buf.toString();
        }

        public boolean isEmpty() {
            return buf.length() == 0;
        }
    }
}
