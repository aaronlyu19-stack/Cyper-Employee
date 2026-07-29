package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件总账条目
 */
@Getter
@AllArgsConstructor
public enum FileTotalAccountEnum {

    TOTAL_LEND_AMOUNT("放款总金额"),
    TOTAL_REPAY_PRINCIPAL("还款总本金"),
    TOTAL_REPAY_INTEREST("还款总利息"),
    TOTAL_REPAY_DAMAGE("还款总罚息"),
    TOTAL_REPAY_REMISSION("总减免"),
    ;

    private String desc;

    /**
     * 获取字符串对应的类型
     *
     * @param value
     * @return
     */
    public static FileTotalAccountEnum getEnum(String value) {
        for (FileTotalAccountEnum curEnum : FileTotalAccountEnum.values()) {
            if (curEnum.toString().equals(value)) {
                return curEnum;
            }
        }
        return null;
    }

}
