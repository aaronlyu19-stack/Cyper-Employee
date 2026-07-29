package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 获取标类型
 *
 * @author zfl
 * @date 2025/3/21 17:41
 */
@Getter
@AllArgsConstructor
public enum ObtainedLabelType {
    compensatory("代偿"), buyback("回购");
    private final String code;
}
