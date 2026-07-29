package cn.caijiajia.loancore.common.resp.customer;

import cn.caijiajia.loancore.common.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 对客子借据响应体
 *
 * @author zfl
 * @date 2025/3/21 18:22
 */
@Getter
@Setter
@ApiModel("对客子借据查询响应体")
@Accessors(chain = true)
public class CustomerSubLoanInfoQueryResp extends BaseResp {

    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户编号")
    private String uid;

    /**
     * 借据列表
     */
    @ApiModelProperty(value = "借据列表", position = 6)
    private List<CustomerSubLoanItem> loanList;
}
