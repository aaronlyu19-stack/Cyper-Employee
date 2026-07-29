package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 还款订单
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/15
 */
@Getter
@Setter
@ApiModel("还款订单")
@Accessors(chain = true)
public class RepayLockLoan {

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @JsonProperty
    private String billNo;
    /**
     * 还款申请计划列表
     */
    @ApiModelProperty("还款申请计划列表")
    @JsonProperty
    private List<RepayLockTerm> repayLockTermList;
}
