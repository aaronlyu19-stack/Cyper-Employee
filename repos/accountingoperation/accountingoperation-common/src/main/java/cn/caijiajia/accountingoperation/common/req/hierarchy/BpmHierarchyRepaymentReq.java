package cn.caijiajia.accountingoperation.common.req.hierarchy;

import cn.caijiajia.accountingoperation.common.bo.hierarchy.BpmAddHierarchyRepaymentBo;
import cn.caijiajia.accountingoperation.common.bo.hierarchy.BpmHierarchyRepaymentBo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-30
 * Time: 3:09 下午
 *
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class BpmHierarchyRepaymentReq {
    private BpmHierarchyRepaymentBo bpmHierarchyRepaymentBo;
    private BpmAddHierarchyRepaymentBo addBpmHierarchyRepaymentBo;
}
