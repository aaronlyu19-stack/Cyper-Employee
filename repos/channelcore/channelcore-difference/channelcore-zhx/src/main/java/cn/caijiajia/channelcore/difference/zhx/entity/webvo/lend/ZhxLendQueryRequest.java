package cn.caijiajia.channelcore.difference.zhx.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ZhxLendQueryRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 111167380123549081L;
    @NotBlank(message = "用户id不为空")
    private String userId;

    @NotBlank(message = "借款订单号不为空")
    private String thirdOrderNo;

    /**
     * 授信流水号
     */
    private String applyNo;

}
