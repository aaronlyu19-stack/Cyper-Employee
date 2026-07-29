package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：操作类型
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum OperationTypeEnum {
    /**
     * 客户模板信息
     */
    QUERY("查询"),
    MODIFY("修改"),

    ;
    private final String desc;

}
