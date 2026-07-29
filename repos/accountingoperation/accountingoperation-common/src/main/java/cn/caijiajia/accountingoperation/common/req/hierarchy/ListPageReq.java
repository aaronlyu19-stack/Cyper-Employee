package cn.caijiajia.accountingoperation.common.req.hierarchy;

import cn.caijiajia.accountingoperation.common.bo.hierarchy.ListPageBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-28
 * Time: 5:14 下午
 *
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ListPageReq {

    /**
     * 当前页
     */
    @ApiModelProperty("当前页")
    private Integer pageNo = 1;
    /**
     * 当前页条数
     */
    @ApiModelProperty("当前页条数")
    private Integer pageSize = 10;

    private String hierarchyRepaymentEntryCode;
    private String hierarchyRepaymentEntryName;
    private String hierarchyRepaymentEntryStatus;

}
