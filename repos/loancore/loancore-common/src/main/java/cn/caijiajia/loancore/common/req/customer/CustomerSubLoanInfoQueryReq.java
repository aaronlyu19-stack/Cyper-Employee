package cn.caijiajia.loancore.common.req.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 资方借据查询请求体
 * @author zfl
 * @date 2025/3/21 14:43
 */
@Getter
@Setter
@ApiModel("资方借据查询响应体")
@Accessors(chain = true)
public class CustomerSubLoanInfoQueryReq {

    /**
     * 客户编号
     */
    @NotBlank(message = "用户uid不能为空")
    @ApiModelProperty(value = "客户编号")
    private String uid;

    /**
     * 主借据号
     */
    @NotEmpty(message = "主借据号不能为空")
    @ApiModelProperty(value = "主借据号")
    List<String> mainBillNo;

    /**
     * 担保公司编码，默认查询中禾信
     */
    @ApiModelProperty(value = "担保公司编码")
    List<String> guaranteeCompanyCode;

    /**
     * @see cn.caijiajia.loancore.common.type.GuaranteeModelEnum
     * 担保类型，默认独立担保
     */
    @NotEmpty(message = "担保模式不能为空")
    @ApiModelProperty(value = "担保模式")
    private List<String> guaranteeModel;


}
