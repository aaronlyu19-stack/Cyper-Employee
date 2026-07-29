package cn.caijiajia.loancore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 借款上报响应体
 * @author zfl
 * @date 2025/4/22 11:32
 */
@Getter
@Setter
@ApiModel("借款上报响应体")
@Accessors(chain = true)
public class LoanReportResp extends BaseResp{

    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户编号")
    private String uid;

    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    private List<String> billNos;
}
