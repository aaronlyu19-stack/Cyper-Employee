package cn.caijiajia.hbloandeal.service.lendv3.bo;

import cn.caijiajia.lendfacade.common.bo.StageBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 还款计划
 *
 * @author sjh
 * @date 2022/4/13 8:54 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTypeBo {
    private String repayTypCode;
    private String repayTypName;
    private boolean defaultRepay = false;
    private boolean enable = true;
    /**
     * 角标
     */
    private String cornerMark;
    /**
     * 备注
     */
    private String remark;

    private Integer priority;

    private List<StageBo> stageBoList;
}
