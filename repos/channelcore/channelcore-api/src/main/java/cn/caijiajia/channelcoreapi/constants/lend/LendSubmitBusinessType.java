package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LendSubmitBusinessType {
	/**
	 * 放款成功后的借据信息以渠道为准
	 */
	LOAN_PLAN_PULLED,
	/**
	 * 放款成功后的借据信息以数禾为准
	 */
	LOAN_PLAN_RETURNED
	;
}
