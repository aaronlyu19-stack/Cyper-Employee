package cn.caijiajia.accountingoperation.common.bo.hierarchy;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-13
 * Time: 2:30 下午
 * @author liuxinkai
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HierarchyBo {
    @ApiModelProperty("id")
    private Integer id;
    @ApiModelProperty("code")
    private String code;

}
