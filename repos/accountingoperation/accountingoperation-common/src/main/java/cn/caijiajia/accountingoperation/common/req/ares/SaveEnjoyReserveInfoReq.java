package cn.caijiajia.accountingoperation.common.req.ares;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 还享花预约保存
 *
 * @author: wuqingwu
 * @create: 2025/09/23 14:24
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveEnjoyReserveInfoReq {

    /**
     * uid
     */
    @NotBlank(message = "uid不能为空")
    private String uid;

    /**
     * 应还金额
     */

    @ApiModelProperty(value = "应还金额")
    @Min(value = 1,message = "应还金额不能为空且大于0")
    private int leftAmount;

    /**
     * 还款金额
     */
    @ApiModelProperty(value = "实还金额")
    @Min(value = 1,message = "实还金额不能为空且大于0")
    private int repayAmount;

    /**
     * 账单号,格式: ["2022-01","2022-02"]
     */
    @ApiModelProperty("账单号")
    @NotEmpty(message = "账单号不能为空")
    private List<String> stmtNoList;

    @ApiModelProperty(value = "是否部分还款：Y-是，N-否")
    @NotBlank(message = "是否部分还款不能为空")
    private String parRepaymentFlag;

    @ApiModelProperty("交易类型，STMT-账单")
    @NotBlank(message = "交易类型不能为空")
    private String tradeType;

    @ApiModelProperty(value = "内部操作员")
    @NotBlank(message = "内部操作员不能为空")
    private String operator;

    @ApiModelProperty(value = "外部操作员")
    @NotBlank(message = "外部操作员不能为空")
    private String extraOperator;

}
