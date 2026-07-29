package cn.caijiajia.accountingoperation.common.req.hierarchy;

import cn.caijiajia.accountingoperation.common.bo.hierarchy.HierarchyBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-13
 * Time: 2:36 下午
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class HierarchyReq {
    @ApiModelProperty("id")
    private Integer id;
    @ApiModelProperty("code")
    private String code;
    // true-启用,false-停用
    @ApiModelProperty("enabled")
    private boolean enabled;
}
