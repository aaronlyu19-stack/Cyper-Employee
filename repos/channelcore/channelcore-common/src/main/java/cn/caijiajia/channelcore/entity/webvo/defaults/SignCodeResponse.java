package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignCodeResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 13261234113222916L;

	private List<SignVo> list;

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	@Builder
	public static class SignVo {

		// 协议类型/环节
		private String stepType;

		//是否强展示
		private List<SignCode> signCodes;


		@Data
		@AllArgsConstructor
		@NoArgsConstructor
		@Builder
		public static class SignCode {
			// 协议编码
			private String signCode;

			// 协议名称
			private String signName;
		}

	}

}
