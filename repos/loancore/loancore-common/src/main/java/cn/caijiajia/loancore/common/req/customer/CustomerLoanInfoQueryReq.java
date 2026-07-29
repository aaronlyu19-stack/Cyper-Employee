package cn.caijiajia.loancore.common.req.customer;

import cn.caijiajia.loancore.common.req.PaginationReq;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 担保记录查询请求对象
 *
 * @author zfl
 * @date 2025/3/21 10:14
 */
@Getter
@Setter
@ApiModel("担保记录查询请求对象")
public class CustomerLoanInfoQueryReq extends PaginationReq {

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @NotBlank(message = "用户uid不能为空")
    private String uid;

    @ApiModelProperty(value = "分期是否有还款标记")
    @JsonProperty
    private Boolean repayFlag;

    /**
     * 分期结清标记
     */
    @ApiModelProperty(value = "payOffFlag")
    @JsonProperty
    private Boolean payOffFlag;

    /**
     * 代偿状态
     * @see cn.caijiajia.loancore.common.type.ActualLabelEnum
     */
    @ApiModelProperty(value = "代偿状态")
    private List<String> actualLabel;

    @ApiModelProperty(value = "订单号")
    private List<String> billNoList;


}
