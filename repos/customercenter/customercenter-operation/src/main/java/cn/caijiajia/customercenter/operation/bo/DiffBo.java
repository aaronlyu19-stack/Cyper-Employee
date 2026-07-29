package cn.caijiajia.customercenter.operation.bo;

import cn.caijiajia.customercenter.operation.enums.ChangeTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：差异Bo
 *
 * @author 刘豪
 * @date 2024/5/2 14:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DiffBo {
    /**
     * 变更前
     */
    private String before;
    /**
     * 变更后
     */
    private String after;
    /**
     * 变更字段
     */
    private String key;

    /**
     * 变更字段名称
     */
    private String name;
    /**
     * 变更类型
     */
    private ChangeTypeEnum changeType;
    /**
     * 操作危险tag
     */
    private String dangerTag;

}
