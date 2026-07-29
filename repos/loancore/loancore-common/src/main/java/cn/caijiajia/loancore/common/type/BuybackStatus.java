package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.util.StringUtils;

/**
 * 回购状态
 */
@Getter
@AllArgsConstructor
public enum BuybackStatus {
    N("未回购"),
    P("预回购"),
    Y("已回购"),

    ;

    /**
     * 描述
     */
    private String desc;

    /**
     * 枚举转换
     * @param indicator str
     * @return enum
     */
    public static BuybackStatus valueFrom(String indicator) {
        if (StringUtils.isEmpty(indicator)) {
            return null;
        }
        return BuybackStatus.valueOf(indicator);
    }
}
