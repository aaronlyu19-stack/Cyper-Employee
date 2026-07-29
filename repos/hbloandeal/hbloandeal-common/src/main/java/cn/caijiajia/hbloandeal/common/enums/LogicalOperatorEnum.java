package cn.caijiajia.hbloandeal.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;


/**
 * @author zhuoLing2298
 * @description LogicalOperatorEnum
 * @date 2021/9/10 6:19 下午
 */
@Getter
@AllArgsConstructor
public enum LogicalOperatorEnum {
    OR("||"),
    AND("&&");
    private String operation;

    public boolean opEquals(String operation) {
        return this.operation.equals(operation);
    }

    /**
     *
     * @param operation
     * @return
     */
    public static LogicalOperatorEnum fromName(String operation) {
        if (StringUtils.isBlank(operation)) {
            return null;
        }
        for (LogicalOperatorEnum logicalOperatorEnum : LogicalOperatorEnum.values()) {
            if (logicalOperatorEnum.operation.equals(operation)) {
                return logicalOperatorEnum;
            }
        }
        return null;
    }
}
