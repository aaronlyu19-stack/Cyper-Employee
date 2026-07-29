package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.util.StringUtils;

@Getter
@AllArgsConstructor
public enum CompensateStatus {
    N("未代偿"),
    P("预代偿"),
    Y("已经代偿"),

    ;

    /**
     * 描述
     */
    private String desc;

    public static boolean notCompensated(CompensateStatus compensateStatus) {
        return StringUtils.isEmpty(compensateStatus) || N == compensateStatus;
    }

    public static CompensateStatus valueFrom(String indicator) {
        if (StringUtils.isEmpty(indicator)) {
            return null;
        }
        return CompensateStatus.valueOf(indicator);
    }
}
