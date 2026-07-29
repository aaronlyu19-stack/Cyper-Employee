package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 结清类型
 */
@Getter
@AllArgsConstructor
public enum PaidOutType {
    EARLY("提前"),
    NORMAL("正常"),
    OVERDUE("逾期"),
    ;

    private final String desc;

    public static PaidOutType computePaidOutType(LocalDate paidOutDate, LocalDate pmtDueDate) {
        if(paidOutDate.isBefore(pmtDueDate)){
            return PaidOutType.EARLY;
        }
        if(paidOutDate.equals(pmtDueDate)){
            return PaidOutType.NORMAL;
        }
        if(paidOutDate.isAfter(pmtDueDate)){
            return PaidOutType.OVERDUE;
        }
        return null;
    }

    /**
     * valueFrom
     *
     * @param value value
     * @return PaidOutType
     */
    public static PaidOutType valueFrom(String value) {
        if (StringUtils.isEmpty(value)) {
            return null;
        }
        return PaidOutType.valueOf(value);
    }

}

