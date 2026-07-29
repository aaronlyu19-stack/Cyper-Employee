package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * 操作类型
 *
 * @author 付晓飞
 * @date 2023/2/20 3:41 下午
 */
@Getter
public enum DataOperationType {

    QUERY("查询"),
    UPDATE("更新"),
    INSERT("插入"),
    DELETE("删除");

    DataOperationType(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private String desc;
}
