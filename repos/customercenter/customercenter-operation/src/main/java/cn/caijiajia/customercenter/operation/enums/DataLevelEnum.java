package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客户信息分级
 * 一级：九要素证件信息
 * 二级：渠道等用户个人信息
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum DataLevelEnum {
    /**
     * 客户信息分级
     * 一级：九要素证件信息
     * 二级：渠道等用户个人信息
     */

    DATA_LEVEL_L1("一级", "一级"),
    DATA_LEVEL_L2("一级", "二级"),
    ;


    private final String code;
    private final String desc;

}
