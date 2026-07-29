package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * <pre>
 * 回灌还款计划
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("回灌还款计划")
public class RechargeTerm {

    /**
     * 期数
     */
    @ApiModelProperty("期数")
    @JsonProperty
    @NotNull(message = "期数不能为空")
    private Integer termNo;
    /**
     * 本金
     */
    @ApiModelProperty("本金")
    @JsonProperty
    @NotNull(message = "本金不能为空")
    private Integer principal;
    /**
     * 利息
     */
    @ApiModelProperty("利息")
    @JsonProperty
    @NotNull(message = "利息不能为空")
    private Integer interest;
    /**
     * 保费
     */
    @ApiModelProperty("保费")
    @JsonProperty
    private Integer guaranteeFee;
    /**
     * 还款日
     */
    @ApiModelProperty("还款日")
    @JsonProperty
    @NotNull(message = "还款日不能为空")
    private Date pmtDueDate;
}
