package cn.caijiajia.accountingoperation.common.bo.hierarchy;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-28
 * Time: 5:16 下午
 *
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ListPageBo {
    /**
     * 当前页
     */
    @ApiModelProperty("当前页")
    private Integer page;
    /**
     * 当前页条数
     */
    @ApiModelProperty("当前页条数")
    private Integer rows;

}
