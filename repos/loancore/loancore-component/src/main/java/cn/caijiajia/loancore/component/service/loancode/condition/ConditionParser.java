package cn.caijiajia.loancore.component.service.loancode.condition;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 条件表达式解析器
 * 支持解析字符串形式的条件表达式为ConditionExpression对象
 * <p>
 * 支持的语法：
 * - 字段比较：postOutAccountStatus == Y
 * - 逻辑运算：&& (AND), || (OR), ! (NOT)
 * - 括号分组：(condition1 || condition2) && condition3
 * - IN运算：postCompensatedStatus in N,P
 * <p>
 * 示例：
 * - "postOutAccountStatus == Y"
 * - "postCompensatedStatus != N"
 * - "postOutAccountStatus == Y && postCompensatedStatus == N"
 * - "(postOutAccountStatus == Y || postOutAccountStatus == N) && postCompensatedStatus != Y"
 *
 * @author zfl
 * @date 2025/12/22
 */
public class ConditionParser {

    /**
     * 解析条件表达式字符串
     *
     * @param expression 条件表达式字符串
     * @return 条件表达式对象
     */
    public static ConditionExpression parse(String expression) {
        if (StringUtils.isEmpty(expression)) {
            return null;
        }

        // 去除首尾空格
        expression = expression.trim();

        if (StringUtils.isEmpty(expression)) {
            return null;
        }

        // 解析OR表达式（优先级最低）
        List<String> orParts = splitByOperator(expression, "||");
        if (orParts.size() > 1) {
            List<ConditionExpression> orConditions = new ArrayList<>();
            for (String part : orParts) {
                ConditionExpression condition = parse(part.trim());
                if (condition != null) {
                    orConditions.add(condition);
                }
            }
            return new OrCondition(orConditions);
        }

        // 解析AND表达式（优先级中等）
        List<String> andParts = splitByOperator(expression, "&&");
        if (andParts.size() > 1) {
            List<ConditionExpression> andConditions = new ArrayList<>();
            for (String part : andParts) {
                ConditionExpression condition = parse(part.trim());
                if (condition != null) {
                    andConditions.add(condition);
                }
            }
            return new AndCondition(andConditions);
        }

        // 解析NOT表达式
        if (expression.startsWith("!")) {
            String innerExpression = expression.substring(1).trim();
            if (innerExpression.startsWith("(") && innerExpression.endsWith(")")) {
                innerExpression = innerExpression.substring(1, innerExpression.length() - 1);
            }
            ConditionExpression innerCondition = parse(innerExpression);
            return new NotCondition(innerCondition);
        }

        // 解析括号表达式
        if (expression.startsWith("(") && expression.endsWith(")")) {
            return parse(expression.substring(1, expression.length() - 1));
        }

        // 解析字段条件表达式
        return parseFieldCondition(expression);
    }

    /**
     * 根据操作符分割表达式（考虑括号嵌套）
     *
     * @param expression 表达式
     * @param operator   操作符
     * @return 分割后的部分列表
     */
    private static List<String> splitByOperator(String expression, String operator) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        int start = 0;

        for (int i = 0; i < expression.length(); i++) {
            char ch = expression.charAt(i);
            if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            } else if (depth == 0) {
                // 检查是否匹配操作符
                if (i + operator.length() <= expression.length()
                        && expression.substring(i, i + operator.length()).equals(operator)) {
                    parts.add(expression.substring(start, i));
                    start = i + operator.length();
                    i += operator.length() - 1; // -1 因为for循环会+1
                }
            }
        }

        // 添加最后一部分
        if (start < expression.length()) {
            parts.add(expression.substring(start));
        }

        // 如果没有找到操作符，返回包含原表达式的单元素列表
        if (parts.isEmpty()) {
            parts.add(expression);
        }

        return parts;
    }

    /**
     * 解析字段条件表达式
     * 格式：fieldName operator value
     * 例如：postOutAccountStatus == Y
     *
     * @param expression 字段条件表达式
     * @return 字段条件对象
     */
    private static FieldCondition parseFieldCondition(String expression) {
        expression = expression.trim();

        // 尝试解析 in 操作符
        if (expression.contains(" in ")) {
            String[] parts = expression.split(" in ", 2);
            if (parts.length == 2) {
                String fieldName = parts[0].trim();
                String value = parts[1].trim();
                return new FieldCondition(fieldName, FieldCondition.Operator.IN, value);
            }
        }

        // 尝试解析 != 操作符
        if (expression.contains("!=")) {
            String[] parts = expression.split("!=", 2);
            if (parts.length == 2) {
                String fieldName = parts[0].trim();
                String value = parts[1].trim();
                return new FieldCondition(fieldName, FieldCondition.Operator.NOT_EQUALS, value);
            }
        }

        // 尝试解析 == 操作符
        if (expression.contains("==")) {
            String[] parts = expression.split("==", 2);
            if (parts.length == 2) {
                String fieldName = parts[0].trim();
                String value = parts[1].trim();
                return new FieldCondition(fieldName, FieldCondition.Operator.EQUALS, value);
            }
        }

        throw new IllegalArgumentException("Invalid field condition expression: " + expression);
    }
}
