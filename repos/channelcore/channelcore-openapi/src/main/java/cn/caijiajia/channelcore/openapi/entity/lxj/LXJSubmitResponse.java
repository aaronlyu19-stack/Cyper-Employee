package cn.caijiajia.channelcore.openapi.entity.lxj;

import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

import java.util.List;

/**
 * 授信结果查询
 * @author xiayu
 */
@Getter
@Setter
@Builder
public class LXJSubmitResponse implements Response {
	private Data content;
	private Long timestamp;

	/**
	 * 业务数据
	 */
	@Getter
	@Setter
	@Builder
	public static class Data{
		private String code;
		private String msg;
		private RefuseInfo bizData;
	}

	/**
	 * 拒绝原因
	 */
	@Getter
	@Setter
	@Builder
	public static class RefuseInfo{
		private Integer result;
		private String reasonDesc;
		private String fundDrawNo;
		private String fundRepayNo;
		private List<Integer> checkType;
	}

}