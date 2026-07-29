package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：操作变更类型
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum ChangeTypeEnum {
    /**
     * 客户模板信息
     */
    ADD("新增"),
    MODIFY("修改"),
    DELETE("删除"),

    ;
    private final String desc;

}
