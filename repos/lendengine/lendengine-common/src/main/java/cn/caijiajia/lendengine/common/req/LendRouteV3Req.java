package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("借款丘比特路由请求")
public class LendRouteV3Req extends LendBaseReq implements ILogExtend {
	@ApiModelProperty(value = "借款金额")
	private Integer lendAmount;
	@ApiModelProperty(value = "期数")
	private Integer stage;
	/**
	 * 参考枚举 {@link cn.caijiajia.lendengine.common.constant.RepaymentEnum}
	 */
	@ApiModelProperty(value = "还款方式")
	private String repayType;
	@NotEmpty(message = "bizSerial流水号不能为空")
	@ApiModelProperty(value = "业务唯一流水号")
	@FlowNodeBizData(type = ContextBizDataType.NO)
	private String bizSerial;
	/**
	 * 参考枚举：{@link cn.caijiajia.lendengine.common.constant.AssetTypeEnum}
	 */
	@NotEmpty(message = "assetType资产类型不能为空")
	@ApiModelProperty(value = "资产类型")
	@Pattern(regexp = "HEAVY|LIGHT", message = "assetType不支持")
	private String assetType;
	@ApiModelProperty(value = "资方bank")
	private String bank;
	@ApiModelProperty(value = "资方assetId")
	private String assetId;
	@ApiModelProperty(value = "优惠券Id")
	private String couponId;
	@ApiModelProperty(value = "排除的资方bank")
	private List<String> excludeBanks;
	@ApiModelProperty(value = "调用方式")
	private LendRouteWayEnum lendRouteWay;
	@ApiModelProperty(value = "借款类型，预借款或正式借款「LOAN、PRELOAN」")
	private String lendType;
	/**
	 * 利率为 23.99% 时，传值：23.99
	 */
	@ApiModelProperty(value = "真实年化费率，" +
			"利率为 23.99% 时，传值：23.99")
	private String actualAnnualFeeRate;

	/**
	 * 业务类型标签
	 * 如果多个，使用英文「,」隔开
	 * 接受传入值：ANY_REPAY, REPAY_ANY, QUICK_LEND, TIMED_LEND
	 */
	@ApiModelProperty(value = "业务类型标签，" +
			"如果多个，使用英文「,」隔开" +
			"接受传入值：ANY_REPAY, REPAY_ANY, QUICK_LEND, TIMED_LEND")
	private String bizTypeTag;

	/**
	 * 是否为首次进入路由
	 */
	@ApiModelProperty(value = "是否为首次进入路由")
	private Boolean firstTimeRoute;

	@ApiModelProperty(value = "是否支持对客额度展示")
	private Boolean customerLimitSupport;

	@ApiModelProperty(value = "还款卡ID")
	private String repayCardId;

	@ApiModelProperty(value = "金额超出范围二次路由标识")
	private Boolean amountOverSecondReRouteFlag;

	@ApiModelProperty(value = "借款路由失败降额灰度")
	private Boolean limitLessGrayFlag;

	@ApiModelProperty(value = "借款耗时埋点流水")
	private String costTrackBizId;

	@ApiModelProperty(value = "额度重审用户标识,额度重审用户:limitReview,非额度重审用户:默认值空")
	private String preLoanTag;

	/**
	 * 用户使用端是否支持权益流程
	 */
	@ApiModelProperty(value = "用户使用端是否支持权益流程")
	private Boolean supportEquity;

	/**
	 * 是否已使用权益
	 */
	@ApiModelProperty(value = "是否已使用权益")
	private Boolean hasUsedEquity;

	@Override
	public Map<String, Object> logExtend() {
		return LendengineCommonUtils.assemblingLogExtend(this);
	}
}
