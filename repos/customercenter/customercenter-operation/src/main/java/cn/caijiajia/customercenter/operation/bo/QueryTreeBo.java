package cn.caijiajia.customercenter.operation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 功能描述：查询数BO
 * 用途： 变更日志查询下拉框映射，通过变更类型查询
 *
 * @author 刘豪
 * @date 2024/6/26 16:16
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryTreeBo {

    /**
     * 内容
     */
    private String title;

    /**
     * 字段
     */
    private String key;

    /**
     * 孩子节点
     */
    private List<QueryTreeBo> children;
}
