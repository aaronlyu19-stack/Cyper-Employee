package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 放款订单查询
 *
 * @author: wuqingwu
 * @create: 2025/07/19 14:53
 */
@Getter
@Setter
@ApiModel("放款订单查询请求对象")
public class LendLoanQueryReq extends PaginationReq{

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @NotBlank(message = "用户uid不能为空")
    @JsonProperty
    private String uid;


    /**
     * 是否包含分期计划
     */
    @ApiModelProperty(value = "是否包含分期计划")
    @JsonProperty
    private Boolean includeTermInfo = Boolean.FALSE;
}
