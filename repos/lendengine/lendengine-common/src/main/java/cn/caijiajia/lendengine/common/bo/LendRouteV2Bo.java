package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
/**
 * 属性参考注解LendRouteV2Req
 */
public class LendRouteV2Bo {
	private String uid;
	private String bizType;
	private String lendSource;
	private Integer lendAmount;
	private Integer stage;
	private String repayType;
	private String bizSerial;
	private String assetType;
	private String bank;
	private String assetId;
	private String reqBizType;

	/**
	 * 轮询排除资方
	 */
	private String excludePollBank;
	/**
	 * 调用来源
	 * LendRouteWayEnum
	 */
	private String lendRouteWay;

	/**
	 * 放款银行卡ID
	 */
	private String lendCardId;

	/**
	 * 还款银行卡ID
	 */
	private String repayCardId;

	/**
	 * 优惠券ID
	 */
	private String couponId;
	/**
	 * 前端传入排除资方
	 */
	private List<String> excludeBanks;

}
