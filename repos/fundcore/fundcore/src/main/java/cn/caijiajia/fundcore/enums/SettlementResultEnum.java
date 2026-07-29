package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工单和解结果枚举
 * 对应中原消金接口协议 settlementResult 字段取值
 *
 * @Author fuxiaofei
 * @Date 2026-05-15
 */
@Getter
@AllArgsConstructor
public enum SettlementResultEnum {

    /** 和解 */
    SETTLEMENT("1", "和解"),
    /** 不和解 */
    NO_SETTLEMENT("2", "不和解"),
    /** 未明 */
    UNKNOWN("3", "未明"),
    /** 失联 */
    LOST_CONTACT("4", "失联");

    /** 外部接口协议值（中原消金协议） */
    private final String code;
    private final String desc;

    /**
     * 根据协议码反查枚举，未知码返回 UNKNOWN
     */
    public static SettlementResultEnum fromCode(String code) {
        for (SettlementResultEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        return UNKNOWN;
    }
}
