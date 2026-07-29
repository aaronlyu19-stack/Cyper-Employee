package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

/**
 * 授信结果查询
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrQueryCreditResponse implements Response {
	private String code;
	private Data data;
	private String success;
	private String desc;
	private Long timestamp;

	/**
	 * 业务数据
	 */
	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Data{
		private String refuseControlDays;
		private String userId;
		private String applyNo;
		private String applyResult;
		private RefuseInfo refuseInfo;
		private String limitType;
	}

	/**
	 * 拒绝原因
	 */
	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class RefuseInfo{
		private String code;
		private String message;
	}

}