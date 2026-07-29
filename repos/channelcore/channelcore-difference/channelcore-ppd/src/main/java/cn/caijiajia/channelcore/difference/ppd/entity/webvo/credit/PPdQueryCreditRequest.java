package cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description QueryCreditRequest
 * @date 2020/7/17 3:12 下午
 */
@Data
public class PPdQueryCreditRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -6229462239577317095L;
	@NotBlank(message = "订单编号不能为空")
    @JSONField(name = "order_no")
    private String orderNo;

}
