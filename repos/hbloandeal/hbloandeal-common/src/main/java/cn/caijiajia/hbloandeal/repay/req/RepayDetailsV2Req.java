package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款详情查询请求参数
 *
 * @author hh～～
 * @date 2024-01-25 16:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayDetailsV2Req {

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("上次返回的最后一个id")
    private String lastId;

    @ApiModelProperty("页码")
    private Integer pageIndex;

    @ApiModelProperty("扩展信息，不需要任何处理，上次接口查询返回")
    private String extendInfo;

    @ApiModelProperty("需要根据订单号查询时传入")
    private String orderNo;

    @ApiModelProperty("资金包id")
    private String  assetId;

    @ApiModelProperty("还款类型")
    private String repayType= "ALL";

    @ApiModelProperty("本次借还记录查询流水")
    private String lendLogBizSerial;

}
