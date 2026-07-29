package cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyRepayTrialRequest extends RestFulRequestBody {


    private static final long serialVersionUID = -4411756979353277601L;
    @NotBlank(message="第三方用户id不能为空")
    private String userId;

    @NotBlank(message="第三方订单号不能为空")
    private String thirdOrderNo;

    @NotBlank(message="还款期数不能为空")
    private String periodNos;

}
