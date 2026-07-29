package cn.caijiajia.fundcore.bo.credit.precheck;

import cn.caijiajia.fundcore.enums.credit.CreditCheckRuleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * 配置驱动的授信字段校验规则
 *
 * <p>叶子规则使用 {@link #field} 指定校验字段（支持 JSONPath，如 {@code $.userInfo.idAddress}），
 * 配合 {@link #threshold} / {@link #expr} 指定阈值。</p>
 *
 * <p>组合规则（{@link CreditCheckRuleType#ANY_OF}/{@link CreditCheckRuleType#ALL_OF}）
 * 使用 {@link #children} 嵌套子规则。</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCheckRuleBo {

    /** 规则类型 */
    private CreditCheckRuleType type;

    /** 校验字段名或 JSONPath（叶子规则用，组合规则忽略） */
    private String field;

    /** 阈值：STRING_LENGTH_* 用 Integer；IN_SET 用 List；REGEX_MATCH 用正则字符串 */
    private Object threshold;

    /** 校验失败时的错误信息 */
    private String errorMsg;

    /** SPEL 表达式（仅 SPEL_EXPR 用），dataJson 通过变量 #data 访问 */
    private String expr;

    /** 子规则（ANY_OF / ALL_OF 组合规则用） */
    private List<CreditCheckRuleBo> children;

    /** 限定生效的 assetId 范围；为空表示该 bank 全部 assetId 都生效 */
    private Set<String> applyAssetIds;
}
