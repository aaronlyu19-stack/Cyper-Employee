package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentBo {
    private String departmentCode;
    private String departmentName;
}
