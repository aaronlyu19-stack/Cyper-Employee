package cn.caijiajia.channelcore.constants.enums;

import com.google.common.base.Preconditions;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

@AllArgsConstructor
public enum PlanStatusEnum {

    LENDING(1,"未到期"),
    PAY_OFF(2,"已还款"),
    OVERDUE(3, "逾期"),
            ;

    @Getter
    private Integer code;

    private String desc;

    public static Integer from(String lendStatus, String exceedStatus) {
        Preconditions.checkArgument(StringUtils.isNotBlank(lendStatus), "lendStatus 不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(exceedStatus), "exceedStatus 不能为空");
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                if ("M0".equals(exceedStatus)) {
                    return LENDING.getCode();
                } else {
                    return OVERDUE.getCode();
                }
            case "PAY_OFF":
                return PAY_OFF.getCode();
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return OVERDUE.getCode();
            case "FAILED":
                return PAY_OFF.getCode();
            default:
                throw new IllegalArgumentException(String.format("%s %s 状态转化异常!", lendStatus, exceedStatus));
        }
    }
}
