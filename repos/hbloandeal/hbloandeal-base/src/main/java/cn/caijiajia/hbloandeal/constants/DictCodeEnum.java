package cn.caijiajia.hbloandeal.constants;

import lombok.Getter;

/**
 * 字典编码code枚举
 *
 * @author weiguangshuai
 * @date 2023/4/21
 */
@Getter
public enum DictCodeEnum {
    REPAY_SUBMIT_DIRECT_ERROR("还款相关话术字典Code");

    private final String desc;

    DictCodeEnum(String desc) {
        this.desc = desc;
    }
}
