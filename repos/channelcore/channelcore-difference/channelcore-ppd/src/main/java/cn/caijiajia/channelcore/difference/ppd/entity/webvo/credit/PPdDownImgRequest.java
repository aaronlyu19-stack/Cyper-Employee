package cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 拍拍贷下载图片
 * 
 * @author xun.wang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdDownImgRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -613833592868524776L;
	@JSONField(name = "order_no")
	private String orderNo;;//接口申请订单号	string	否	SS1102760576011993088
	@JSONField(name = "file_name")
	private String fileName;//	下载文件名（在用户信息接口里推送）	string	否	25c5211aa734402db55ced18dff8c7a2

}
