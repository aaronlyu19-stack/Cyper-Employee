package cn.caijiajia.lendengine.lendfront.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LendContext {

	/**
	 * uid
	 */
	private String uid;

	/**
	 * 业务类型
	 */
	private String bizType;

	/**
	 * 借款来源
	 */
	private String lendSource;
}
