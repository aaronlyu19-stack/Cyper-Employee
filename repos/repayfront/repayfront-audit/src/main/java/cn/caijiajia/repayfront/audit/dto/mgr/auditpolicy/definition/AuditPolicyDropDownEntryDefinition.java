package cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditPolicyDropDownEntryDefinition {

    /**
     * 展示名字
     */
    @NotBlank(message = "entry.caption 不能为空「该选项未配置名称」")
    private String caption;

    /**
     * 取值
     */
    @NotBlank(message = "entry.value 不能为空「该选项未配置取值」")
    private String value;
}
