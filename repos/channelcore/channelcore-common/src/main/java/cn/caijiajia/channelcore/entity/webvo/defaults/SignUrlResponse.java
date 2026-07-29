package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignUrlResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 13261234113212916L;

	private List<SignVo> list;

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	@Builder
	public static class SignVo {

		// 合同名称
		private String title;

		//是否强展示
		private int isShow;

		//协议链接
		private String url;

		//协议code
		private String templateCode;
	}

}
