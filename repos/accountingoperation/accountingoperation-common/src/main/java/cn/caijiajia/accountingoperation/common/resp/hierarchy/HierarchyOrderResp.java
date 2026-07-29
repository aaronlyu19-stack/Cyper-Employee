package cn.caijiajia.accountingoperation.common.resp.hierarchy;

import cn.caijiajia.accountingoperation.common.bo.hierarchy.HierarchyOrderBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class HierarchyOrderResp {
    private List<HierarchyOrderBo> hierarchyOrderBos;

}