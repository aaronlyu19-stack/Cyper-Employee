package cn.caijiajia.accountingoperation.common.req;

import cn.caijiajia.accountingoperation.common.constants.RebuildAuditStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RebuildAuditReq {

    @NotEmpty
    private String workOrderNo;

    @NotEmpty
    private String adjustReason;

    @NotEmpty
    private String adjustDesc;

    @NotNull
    private RebuildAuditStatusEnum rebuildAuditStatus;

    @NotEmpty
    private String taskId;
}
