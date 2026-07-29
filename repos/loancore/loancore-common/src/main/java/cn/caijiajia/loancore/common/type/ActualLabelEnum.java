package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 实结标
 *
 * @author zfl
 * @date 2025/3/21 17:41
 */
@Getter
@AllArgsConstructor
public enum ActualLabelEnum {
    benefit("分润"), compensatory("代偿"), buyback("回购");
    private final String code;

}
