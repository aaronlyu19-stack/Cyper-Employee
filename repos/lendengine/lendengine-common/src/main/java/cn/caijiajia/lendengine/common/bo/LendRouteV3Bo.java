package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 借款路由数据BO
 *
 * @author 付晓飞
 * @date 2025/7/2 17:20
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRouteV3Bo {
	@FlowNodeBizData(type = ContextBizDataType.UID)
	private String uid;
	private String bizType;
	private String lendSource;
	private Integer lendAmount;
	private Integer stage;
	private String repayType;
	/**
	 * 借款申请业务流水号，对应于lendApply的BizSerial
	 */
	@FlowNodeBizData(type = ContextBizDataType.NO)
	private String lendApplyBizSerial;
	/**
	 * 与当前路由资方绑定的业务流水号，对应于LendRecord的BizSerial
	 */
	private String bizSerial;
	private String assetType;
	private String bank;
	private String assetId;
	private String reqBizType;
	private String productCd;
	@ApiModelProperty("借款类型")
	private String lendType;
	/**
	 * 借款类型灰度用
	 */
	private Boolean preLendGray;
	@ApiModelProperty("轮询排除资方")
	private String excludePollBank;
	@ApiModelProperty("调用来源")
	private LendRouteWayEnum lendRouteWay;
	@ApiModelProperty("放款银行卡ID")
	private String lendCardId;
	@ApiModelProperty("还款银行卡ID")
	private String repayCardId;
	@ApiModelProperty("优惠券ID")
	private String couponId;
	@ApiModelProperty("前端传入排除资方")
	private List<String> excludeBanks;
	/**
	 * 轮询白名单（REQ-34839 息费明细改造）：允许参与放款轮询的 assetId 集合 = 支持路由的资金列表（大列表）∪ {ZYB}。
	 * 仅在借款确认传入支持路由的资金列表时设值；为空则准入前置不做白名单过滤（降级，行为同现状）。
	 */
	@ApiModelProperty("轮询白名单assetId集合(支持路由的资金列表∪ZYB)")
	private List<String> allowPollAssetIds;
	@ApiModelProperty("资方失败原因")
	private Map<String, String> bankFailReasons;
	@ApiModelProperty("主要针对还享花 值为FLASH_PAY  STORE_PAY")
	private String product;
	@ApiModelProperty("请求渠道")
	private String requestSource;
	@ApiModelProperty("轮询-真实年化利率")
	private BigDecimal annualFeeRate;

	/**
	 * 业务类型标签
	 */
	@ApiModelProperty(value = "业务类型标签")
	private Set<BizTypeTagCode> bizTypeTagCodeSet;

	@ApiModelProperty("lendengine内部请求输入项")
	private Map<String, Object> leReqFacts;
	@ApiModelProperty("lendengine内部自产输入项")
	private Map<String, Object> leInnerFacts;
	/**
	 * 是否为首次进入路由
	 */
	@ApiModelProperty(value = "是否为首次进入路由")
	private Boolean firstTimeRoute;
	/**
	 * 是否为异步路由
	 */
	@ApiModelProperty(value = "是否为异步路由")
	private Boolean asyncRoute;

	@ApiModelProperty("营销方案内还款方式和productCd对应关系,key:还款方式,value:productCd")
	private Map<String, String> repayTypeProductCdMap;

	@ApiModelProperty(value = "是否支持对客额度展示")
	private Boolean customerLimitSupport;

	@ApiModelProperty(value = "用户真实额度（对客额度需求）")
	private Integer availableMaxLimit;

	@ApiModelProperty(value = "对客额度（对客额度需求）")
	private Integer customerAvailableLimit;

	/**
	 * 内部使用，跟踪流水号
	 */
	private String traceSerial;

	@ApiModelProperty(value = "借款路由失败降额灰度")
	private Boolean limitLessGrayFlag;

	@ApiModelProperty(value = "金额超出范围二次路由标识")
	private Boolean amountOverSecondReRouteFlag;

	@ApiModelProperty(value = "借款耗时埋点流水")
	private String costTrackBizId;

	@ApiModelProperty(value = "额度重审用户标识,额度重审用户:limitReview,非额度重审用户:默认值空")
	private String preLoanTag;

	/**
	 * 用户支持权益流程
	 */
	private boolean supportEquity;

	/**
	 * 用户是否使用权益
	 */
	private boolean hasUsedEquity;

	/**
	 * 借款要素哈希key
	 */
	private String lendElementsHashKey;
	public Map<String, Object> fetchReqFacts() {
		if (leReqFacts == null) {
			leReqFacts = Maps.newHashMap();
		}
		return leReqFacts;
	}

	public Map<String, Object> fetchInnerFacts() {
		if (leInnerFacts == null) {
			leInnerFacts = Maps.newHashMap();
		}
		return leInnerFacts;
	}

	public Map<String, String> fetchRepayTypeProductCdMap() {
		if (repayTypeProductCdMap == null) {
			repayTypeProductCdMap = new HashMap<>();
		}
		return repayTypeProductCdMap;
	}
}
