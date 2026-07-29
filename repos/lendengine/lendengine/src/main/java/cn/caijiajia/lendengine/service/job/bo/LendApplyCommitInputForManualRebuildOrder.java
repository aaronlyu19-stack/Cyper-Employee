package cn.caijiajia.lendengine.service.job.bo;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author limingliang
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LendApplyCommitInputForManualRebuildOrder extends LendApplyCommitInput {

    @NotBlank(message = "parentBizSerial 不能为空")
    private String parentBizSerial;

    @NotNull(message = "originApplyTime 不能为空")
    private Date originApplyTime;

    @NotNull(message = "dockingLendDate 不能为空")
    private Date dockingLendDate;
}
