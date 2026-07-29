package cn.caijiajia.loancore.common.req;

import cn.caijiajia.loancore.common.type.DeductType;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 还款申请请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款申请请求对象")
@Accessors(chain = true)
public class RepayApplyReq {

    /**
     * 还款流水号
     */
    @ApiModelProperty("还款流水号")
    @NotBlank(message = "还款流水号不能为空")
    @JsonProperty
    private String repaySerialNo;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @NotBlank(message = "用户id不能为空")
    @JsonProperty
    private String uid;
    /**
     * 还款日期
     */
    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    @JsonProperty
    private Date repayDay;
    /**
     * 还款方式
     *
     * @see DeductType
     */
    @ApiModelProperty(value = "还款方式")
    @NotBlank(message = "还款方式不能为空")
    @JsonProperty
    private String deductType;
    /**
     * 还款订单列表
     */
    @Valid
    @ApiModelProperty("还款订单列表")
    @JsonProperty
    @NotEmpty(message = "还款订单列表不能为空")
    private List<RepayLoan> repayLoanList;

}
