package cn.caijiajia.loancore.common.resp.fund;

import cn.caijiajia.loancore.common.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author zfl
 * @date 2025/3/21 14:43
 */
@Getter
@Setter
@ApiModel("资方子借据查询响应体")
@Accessors(chain = true)
public class FundSubLoanInfoQueryResp extends BaseResp {

    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户编号")
    private String uid;

    /**
     * 资方信息
     */
    @ApiModelProperty(value = "资方子借据")
    List<FundSubLoanItem> fundSubLoanItems;

}
