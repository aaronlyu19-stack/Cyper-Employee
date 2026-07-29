package cn.caijiajia.repayfront.audit.dto.repay.output;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayElementSubmitOutput {

    @NotNull(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    @NotBlank(message = "repayElementNo 不能为空")
    private String repayElementNo;

    /**
     * ACCEPTED("审核通过"),
     * REJECTED("审核拒绝"),
     * AUDITING("审核处理中"),
     */
    @NotNull(message = "status 不能为空")
    private AuditStatus status;
}
