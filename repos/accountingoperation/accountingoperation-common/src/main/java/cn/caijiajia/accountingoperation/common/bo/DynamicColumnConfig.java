package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DynamicColumnConfig {
    /** 类型 */
    private String  type;
    /** 所有列，&分隔 */
    private String columnNames;

    /**
     * 模版名称，带后缀，如：模板.xlsx
     */
    private String templateFileName;
}
