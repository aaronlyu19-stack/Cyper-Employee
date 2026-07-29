package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.lendengine.common.bo.LendQuestion;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款路由「轻资产」响应")
public class LendRouteV3Resp extends LendengineBaseResp {
	/**
	 * 资方
	 */
	@ApiModelProperty(value = "资方")
	private String assetBank;
	/**
	 * 资方产品
	 */
	@ApiModelProperty(value = "资金包")
	private String assetProductId;
	/**
	 * 下限
	 */
	@ApiModelProperty(value = "金额下限")
	private Integer minLend;
	/**
	 * 上限
	 */
	@ApiModelProperty(value = "金额上限")
	private Integer maxLend;

	@ApiModelProperty(value = "可用额度金额上限")
	private Integer availableMaxLend;

	/**
	 * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
	 */
	@ApiModelProperty(value = "借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)")
	private String lendAccountType;

	/**
	 * 问卷
	 */
	@ApiModelProperty(value = "问卷")
	private List<LendQuestion> loanQuestions;

	/**
	 * 资方期数
	 */
	@ApiModelProperty(value = "资方期数")
	private List<StageBoV3> stageList;

	/**
	 * 还款方式
	 */
	@ApiModelProperty(value = "还款方式")
	private List<RepayTypeBoV3> repayTypList;

	/**
	 * 轻资产资方列表
	 */
	@ApiModelProperty(value = "轻资产资方列表")
	private List<BankInfoBo> banksInfo;

	/**
	 * 轻资产需要；判断当前用户是否能借款
	 * 0:不可借款
	 * 1:可以借款
	 */
	@ApiModelProperty(value = "轻资产需要；判断当前用户是否能借款\n" +
			"0:不可借款\n" +
			"1:可以借款")
	private String loanAllow;

	/**
	 * 轻资产需要
	 * 不可借款原因
	 */
	@ApiModelProperty(value = "轻资产需要\n" +
			"不可借款原因")
	private String loanMsg;

	@ApiModelProperty(value = "轻资产需要\n" +
			"不可借款原因code码")
	private Integer loanCode;

	/**
	 * 轻资产透传
	 */
	@ApiModelProperty(value = "轻资产透传")
	private List<String> resultNo;

	/**
	 * APP上是否展示卡片位 ，Y就是展示，N就是不展示
	 */
	@ApiModelProperty(value = "APP上是否展示卡片位 ，Y就是展示，N就是不展示")
	private String appLayout;

	/**
	 * 是否为轻资产预借款,内部参数
	 */
	private boolean lightPreLoan;

	/**
	 * 重转轻标识
	 */
	@ApiModelProperty(value = "重转轻标识：true(跳转)/false(不跳转)")
	private boolean heavyToLight;

	/**
	 * 断直连模式
	 */
	@ApiModelProperty(value = "断直连模式")
	private String businessModel;

	/**
	 * 资方放款模式
	 */
	@ApiModelProperty(value = "资方放款模式")
	private String fundLendMode;

	/**
	 * 资方担保模式
	 */
	@ApiModelProperty(value = "资方担保模式")
	private String fundGuaranteeMode;

	/**
	 * 可用分期列表
	 */
	@ApiModelProperty(value = "可用分期列表")
	private List<Integer> enableStages;

	@ApiModelProperty(value = "是否可使用权益")
	private Boolean canUseEquity;

	/**
	 * 勾选权益后的对客权益利率
	 */
	@ApiModelProperty(value = "勾选权益的对客利率（可以使用权益时返回）")
	private BigDecimal equityCustomerRate;

	// ========== REQ-34839 息费明细改造新增字段 ==========

	/**
	 * 支持路由的资金列表（即「大列表」，REQ-34839 息费明细改造）：
	 * (可排序资金列表 ∪ 暂无头寸资金列表) − {ZYB}，按 assetId 去重、当前路出资金包置首。
	 * 总开关关闭/未命中灰度时为 null/空，下游需兼容。前端按 inSortableFundList 标记优先取可排序资金列表。
	 */
	@ApiModelProperty(value = "支持路由的资金列表（息费明细外露资方展示储备池，带inSortableFundList标记）")
	private List<RoutableFundBo> routableFundList;

}
