package cn.caijiajia.hbloandeal.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/7/11
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "打包还款校验请求参数")
public class PackRepayCheckReq {

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("还款信息列表")
    private List<String> repaymentList;

    @ApiModelProperty("还款类型")
    private String repaymentType;

    @ApiModelProperty("还款总金额")
    private Integer totalAmount;

    @ApiModelProperty("业产品类型")
    private String productType;

    @ApiModelProperty("还享花帐期列表")
    private List<String> billCycleList;
}
