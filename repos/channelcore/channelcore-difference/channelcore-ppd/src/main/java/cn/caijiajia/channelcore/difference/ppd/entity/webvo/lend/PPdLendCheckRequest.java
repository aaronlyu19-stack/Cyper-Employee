package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdLendCheckRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1111112322222311L;
    @JSONField(name = "order_no")
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

}
