package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;


/**
 *  @desc  ：还款通知类型
 *  @auth  ：majc
 *  @date  ：2023/5/12
 **/
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum RepayNotifyType {

    /**
     * 01 主动还款,02 到期扣款
     */
    REPAY("01", "主动还款"),
    DUE_BATCH_DEDUCT("02", "到期扣款"),
    ;

    private String code;

    private String desc;

    public static RepayNotifyType code2Enum(String code) {
        if (StringUtils.isEmpty(code)) {
            return null;
        }
        for (RepayNotifyType type : RepayNotifyType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

}
