package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.component.bo.common.TagChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 字段条件表达式
 * 支持比较运算：==、!=、in
 *
 * @author zfl
 * @date 2025/12/22
 */
@Getter
@AllArgsConstructor
public class FieldCondition implements ConditionExpression {

    /**
     * 字段名称
     */
    private String fieldName;

    /**
     * 操作符
     */
    private Operator operator;

    /**
     * 期望值
     */
    private String expectedValue;

    @Override
    public boolean evaluate(TermChangeBO termChangeBO) {
        if (termChangeBO == null || StringUtils.isEmpty(fieldName)) {
            return false;
        }

        Object actualValue = getFieldValue(termChangeBO, fieldName);
        if (actualValue == null) {
            return false;
        }

        String actualValueStr = actualValue.toString();

        switch (operator) {
            case EQUALS:
                return actualValueStr.equals(expectedValue);
            case NOT_EQUALS:
                return !actualValueStr.equals(expectedValue);
            case IN:
                List<String> values = Arrays.stream(expectedValue.split(","))
                        .map(String::trim)
                        .collect(Collectors.toList());
                return values.contains(actualValueStr);
            default:
                return false;
        }
    }

    /**
     * 根据字段名获取TermChangeBO中的值
     *
     * @param termChangeBO 分期变更信息
     * @param fieldName    字段名
     * @return 字段值
     */
    private Object getFieldValue(TermChangeBO termChangeBO, String fieldName) {
        switch (fieldName) {
            case "postOutAccountStatus":
                return termChangeBO.getPostOutAccountStatus();
            case "preOutAccountStatus":
                return termChangeBO.getPreOutAccountStatus();
            case "postCompensatedStatus":
                return termChangeBO.getPostCompensatedStatus();
            case "preCompensatedStatus":
                return termChangeBO.getPreCompensatedStatus();
            case "postBuybackStatus":
                return termChangeBO.getPostBuybackStatus();
            case "preBuybackStatus":
                return termChangeBO.getPreBuybackStatus();
            case "postOwnedOrg":
                return termChangeBO.getPostOwnedOrg();
            case "preOwnedOrg":
                return termChangeBO.getPreOwnedOrg();
            case "postDueLabel":
                return termChangeBO.getPostDueLabel();
            case "preDueLabel":
                return termChangeBO.getPreDueLabel();
            case "postActualLabel":
                return termChangeBO.getPostActualLabel();
            case "preActualLabel":
                return termChangeBO.getPreActualLabel();
            case "preTagType.P":
                return termChangeBO.getTermTagChangeBOS().stream().filter(tagChangeBO -> tagChangeBO.getTagKind() == TagKind.P).map(TagChangeBO::getPreTagType).findFirst().orElse( null);
            case "postTagType.P":
                return termChangeBO.getTermTagChangeBOS().stream().filter(tagChangeBO -> tagChangeBO.getTagKind() == TagKind.P).map(TagChangeBO::getPostTagType).findFirst().orElse( null);
            case "preTagType.H":
                return termChangeBO.getTermTagChangeBOS().stream().filter(tagChangeBO -> tagChangeBO.getTagKind() == TagKind.H).map(TagChangeBO::getPreTagType).findFirst().orElse( null);
            case "postTagType.H":
                return termChangeBO.getTermTagChangeBOS().stream().filter(tagChangeBO -> tagChangeBO.getTagKind() == TagKind.H).map(TagChangeBO::getPostTagType).findFirst().orElse( null);
            default:
                return null;
        }
    }

    /**
     * 操作符枚举
     */
    public enum Operator {
        /**
         * 等于
         */
        EQUALS("=="),
        /**
         * 不等于
         */
        NOT_EQUALS("!="),
        /**
         * 包含于（in）
         */
        IN("in");

        private final String symbol;

        Operator(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }

        /**
         * 根据符号获取操作符
         *
         * @param symbol 符号
         * @return 操作符
         */
        public static Operator fromSymbol(String symbol) {
            for (Operator op : values()) {
                if (op.symbol.equals(symbol)) {
                    return op;
                }
            }
            throw new IllegalArgumentException("Unknown operator: " + symbol);
        }
    }
}