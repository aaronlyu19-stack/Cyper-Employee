package cn.caijiajia.fundcore.enums.credit;

/**
 * 授信字段校验规则类型
 *
 * <p>叶子规则：</p>
 * <ul>
 *   <li>{@link #NOT_BLANK}         —— 字段非空</li>
 *   <li>{@link #STRING_LENGTH_GT}  —— 字符串长度 &gt; threshold</li>
 *   <li>{@link #STRING_LENGTH_GTE} —— 字符串长度 &ge; threshold</li>
 *   <li>{@link #REGEX_MATCH}       —— 字符串匹配正则 threshold</li>
 *   <li>{@link #IN_SET}            —— 字段值在 threshold 列表内</li>
 *   <li>{@link #SPEL_EXPR}         —— 兜底，按 SPEL 表达式 expr 求值（dataJson 通过变量 #data 访问）</li>
 * </ul>
 *
 * <p>组合规则：</p>
 * <ul>
 *   <li>{@link #ANY_OF} —— 子规则任一通过即通过（OR 语义，常用于 fallback）</li>
 *   <li>{@link #ALL_OF} —— 子规则全部通过才算通过（AND 语义）</li>
 * </ul>
 */
public enum CreditCheckRuleType {
    NOT_BLANK,
    STRING_LENGTH_GT,
    STRING_LENGTH_GTE,
    REGEX_MATCH,
    IN_SET,
    SPEL_EXPR,
    ANY_OF,
    ALL_OF
}
