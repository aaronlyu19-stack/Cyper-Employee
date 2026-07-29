package cn.caijiajia.loancore.common.req.fund;

import cn.caijiajia.loancore.common.req.RechargeTerm;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 资方借款入账请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("借款入账请求对象")
public class FundLendIncomeReq {

    /**
     * 请求流水号(并发控制)
     */
    @ApiModelProperty(value = "请求流水号(并发控制)")
    @NotBlank(message = "请求流水号不能为空")
    @JsonProperty
    private String reqSerial;
    /**
     * 业务流水号(放款流水号)
     */
    @ApiModelProperty(value = "业务流水号(放款流水号)")
    @NotBlank(message = "业务流水号不能为空")
    @JsonProperty
    private String bizSerial;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @NotBlank(message = "用户uid不能为空")
    @JsonProperty
    private String uid;
    /**
     * 客户号
     */
    @ApiModelProperty("客户号")
    @NotBlank(message = "客户号不能为空")
    @JsonProperty
    private String customerNo;
    /**
     * 放款信息
     */
    @Valid
    @ApiModelProperty(value = "放款信息")
    @NotNull(message = "放款信息不能为空")
    @JsonProperty
    private FundWithdrawInfo withdraw;
    /**
     * 回灌还款计划列表
     */
    @Valid
    @ApiModelProperty("回灌还款计划列表")
    @JsonProperty
    private List<RechargeTerm> rechargeTermList;

    /**
     * 放款成功时间
     */
    @ApiModelProperty("回灌放款时间")
    @JsonProperty
    private Date rechargeWithdrawDate;


}
