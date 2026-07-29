package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TeLendStatus {

	LEND_SUCCESS("lent","借款成功",LendStatus.SUCCESS),
	LEND_FAIL("lendFailed","借款失败",LendStatus.FAILED),
	LENDING("lending","放款中",LendStatus.PROCESSING),
    ;

	private final String teCode;
    private final String desc;
    private final LendStatus localLendStatus;
}
