package cn.caijiajia.fundcore.enums;


import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Objects;

/**
 * @author liuchenglong
 * @date 2021/09/27 上午9:53
 */
public enum BackTrackingEnum {

    /**
     * 0-无需一键用信，1-风控补录
     */
    NO_ONE_CLICK_LEND("0", "无需一键用信", "1"),
    /**
     * 1-一键用信，2-再分发补录
     */
    ONE_CLICK_LEND("1", "一键用信", "2");

    /**
     * 一键用信标识
     */
    private final String code;
    /**
     * 一键用信描述
     */
    private final String desc;
    /**
     * 补录类型
     */
    private final String inputType;

    BackTrackingEnum(String code, String desc, String inputType) {
        this.code = code;
        this.desc = desc;
        this.inputType = inputType;
    }

    public String getDesc() {
        return desc;
    }

    public String getCode() {
        return code;
    }

    public String getInputType() {
        return inputType;
    }

    public static BackTrackingEnum getItem(String code) {
        for (BackTrackingEnum item : values()) {
            if (Objects.equals(item.getCode(), code)) {
                return item;
            }
        }
        throw new CjjClientException(ErrorResponse.NO_SUPPORT_CODE, "枚举code无法匹配");
    }

    public static BackTrackingEnum getByName(String name) {
        for (BackTrackingEnum item : values()) {
            if (Objects.equals(name, item.name())) {
                return item;
            }
        }
        throw new CjjClientException(ErrorResponse.NO_SUPPORT_CODE, "枚举name无法匹配");
    }
}
