package cn.caijiajia.feecalculator.common.v3.resp;

import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-20 15:02
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("账期制响应")
public class BillRepaymentTrialResp {

    @ApiModelProperty("优惠券维度试算结果")
    List<CouponRepaymentTrialResp> couponRepaymentTrialResps;

}
