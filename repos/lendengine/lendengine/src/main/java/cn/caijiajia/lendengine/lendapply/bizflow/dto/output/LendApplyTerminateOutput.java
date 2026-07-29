package cn.caijiajia.lendengine.lendapply.bizflow.dto.output;

import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import lombok.*;

/**
 * @author limingliang
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendApplyTerminateOutput extends LendengineBaseResp implements ICommonLendApplyOutputStatusSetter {

    /**
     * 订单编号
     */
    private String stageOrderNo;

    /**
     * 借款申请状态
     */
    private LendApplyStatus applyStatus;

    /**
     * 借款申请状态描述
     */
    private String applyStatusDesc;

    /**
     * 放款记录状态
     */
    private LendStatus recordStatus;

    /**
     * 放款记录状态描述
     */
    private String recordStatusDesc;
}
