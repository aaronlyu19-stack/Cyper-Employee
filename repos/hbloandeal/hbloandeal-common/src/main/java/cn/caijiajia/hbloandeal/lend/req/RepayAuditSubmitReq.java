package cn.caijiajia.hbloandeal.lend.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author shehong
 * @date 2020-03-06
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayAuditSubmitReq {

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("需要客服审核的订单号/帐期号集合")
    private List<String> earlySettleOrderNoList;

    @ApiModelProperty("产品类型")
    private String productType;
}
