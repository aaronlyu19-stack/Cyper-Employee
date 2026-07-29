package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <strong>审核额度查询</strong>
 * 
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditLimitRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 3226429091401239998L;

	private String userId;

	private String applyNo;

}
