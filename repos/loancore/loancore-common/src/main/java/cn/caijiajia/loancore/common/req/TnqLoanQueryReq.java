package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * <pre>
 * 订单查询请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("订单查询请求对象")
public class TnqLoanQueryReq {

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @NotBlank(message = "用户uid不能为空")
    @JsonProperty
    private String uid;
    /**
     * 订单信息列表
     */
    @ApiModelProperty(value = "订单信息列表")
//    @NotEmpty(message = "订单信息不能为空")
    @JsonProperty
    @Valid
    private List<TnqLoanTermInfo> loanTermInfoList;
    /**
     * 订单状态列表
     *
     * @see cn.caijiajia.loancore.common.type.LoanStatus
     */
    @ApiModelProperty(value = "订单状态列表")
    @JsonProperty
    private List<String> loanStatusList;

}
