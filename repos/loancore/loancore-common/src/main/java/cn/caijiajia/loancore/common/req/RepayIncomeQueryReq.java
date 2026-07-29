package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 还款入账明细查询请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款入账明细查询请求对象")
public class RepayIncomeQueryReq {

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @NotBlank(message = "用户uid不能为空")
    @JsonProperty
    private String uid;
    /**
     * 还款锁单流水号
     */
    @ApiModelProperty(value = "还款锁单流水号")
    @NotBlank(message = "还款锁单流水号不能为空")
    @JsonProperty
    @Valid
    private String repaySerialNo;

}
