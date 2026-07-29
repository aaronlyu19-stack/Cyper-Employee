package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <pre>
 * 还款入账请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款入账请求对象")
@Accessors(chain = true)
public class RepayIncomeReq {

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
     * 还款订单列表
     */
    @Valid
    @ApiModelProperty("还款订单列表")
    @JsonProperty
    @NotEmpty(message = "还款订单列表不能为空")
    private List<RepayIncomeLoan> repayIncomeLoanList;
    /**
     * 还款扣款单列表
     */
    @ApiModelProperty("还款扣款单列表")
    @JsonProperty
    @NotEmpty(message = "还款扣款单列表不能为空")
    private List<DeductInfo> deductDetailList;

}
