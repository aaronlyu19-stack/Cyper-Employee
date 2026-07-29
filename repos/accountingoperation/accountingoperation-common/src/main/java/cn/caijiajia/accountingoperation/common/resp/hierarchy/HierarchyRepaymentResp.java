package cn.caijiajia.accountingoperation.common.resp.hierarchy;

import cn.caijiajia.accountingoperation.common.bo.hierarchy.HierarchyRepaymentBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class HierarchyRepaymentResp {
    /**
     * id
     */
    @ApiModelProperty("id")
    private Integer id;
    /**
     * 还款入账顺序代码
     */
    @ApiModelProperty("还款入账顺序代码")
    private String hierarchyRepaymentEntryCode;
    /**
     * 还款入账顺序名称
     */
    @ApiModelProperty("还款入账顺序名称")
    private String hierarchyRepaymentEntryName;
    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String hierarchyRepaymentEntryDesciption;
    /**
     * 还款入账顺序
     */
    @ApiModelProperty("还款入账顺序")
    private String hierarchyRepaymentEntryOrder;
    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private String createdBy;
    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    private String updatedBy;
}