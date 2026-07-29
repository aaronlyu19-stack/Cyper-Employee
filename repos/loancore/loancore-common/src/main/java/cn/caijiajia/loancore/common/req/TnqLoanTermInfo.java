package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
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
public class TnqLoanTermInfo {

    @ApiModelProperty(value = "借据号")
    @NotBlank(message = "billNo不能为空")
    @JsonProperty
    private String billNo;
    /**
     * 分期期数列表
     */
    @ApiModelProperty(value = "分期期数列表")
    @JsonProperty
    private List<Integer> termNoList;
    /**
     * 分期号列表
     */
    @ApiModelProperty(value = "订单号列表")
    @JsonProperty
    private List<String> termIdList;
}
