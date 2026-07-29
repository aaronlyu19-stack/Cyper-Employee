package cn.caijiajia.repayfront.audit.dto.bpm.input;

import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2020/3/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BpmResultMsgInput {

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotBlank(message = "operator 不能为空")
    private String operator;

    @NotNull(message = "bpmAuditStatus 不能为空")
    private BpmStatus bpmAuditStatus;
}
