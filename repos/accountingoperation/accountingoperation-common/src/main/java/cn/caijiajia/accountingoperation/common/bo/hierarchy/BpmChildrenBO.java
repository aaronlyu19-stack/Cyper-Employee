package cn.caijiajia.accountingoperation.common.bo.hierarchy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-02
 * Time: 11:34 上午
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class BpmChildrenBO {
    private String columnName;
    private String isHighLight;
    private String oldValue;
    private String newValue;

}
