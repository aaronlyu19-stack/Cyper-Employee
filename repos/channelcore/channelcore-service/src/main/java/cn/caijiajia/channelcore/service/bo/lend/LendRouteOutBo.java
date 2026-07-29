package cn.caijiajia.channelcore.service.bo.lend;

import java.util.ArrayList;
import java.util.List;

import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class LendRouteOutBo extends AbstractSerializable {
	private static final long serialVersionUID = -8172671718650495959L;
	/** 资方 **/
	private String assetBank;
	/** 资方产品 **/
	private String assetProductId;
	/** 最小期数最低可借 **/
	private Integer minLend = 0;
	/** 最大期数最低可借 **/
	private Integer maxLend = 0;
	/** 可用额度 **/
	private Integer availableLimit = 0;
	/** 借款账户类型(API_ASSET,API_LIGHT) **/
	private String lendAccountType;
	/** 轻资产资方列表 **/
	private List<AssetBankBo> banksInfo = new ArrayList<>();
	/** 轻资产是否能借款 0（不可借款）、1（可以借款）**/
	private String loanAllow;
	/** 轻资产透传 **/
	private List<String> resultNo = new ArrayList<>();
	/** 资方期数 **/
	private List<StageBo> stageList = new ArrayList<>();
	/** 优惠券ID **/
	private String couponId;
	private String uid;
	/** 资方放款模式(断直连) **/
	private String fundLendMode;

	/**
	 * 借款路由流水号
	 */
	private String routeBizSerial;

	/**
	 * 是否可使用权益
	 */
	private Indicator canUseEquity;

	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
    @Setter
	public static class StageBo extends AbstractSerializable {
		private static final long serialVersionUID = 8747970226146960659L;
		/** 期数 **/
		@Builder.Default
		private Integer stage = 0;
		/** 最小借款金额 **/
		@Builder.Default
		private Integer min = 0;
		/** 最大借款金额 **/
		@Builder.Default
		private Integer max = 0;
		/** 默认期数 **/
		@Builder.Default
		private boolean defaultStage = false;
		/** 是否启动 **/
		@Builder.Default
		private boolean enable = false;
		/** 角标 **/
		private String cornerMark;
		/** 推荐语 **/
		private String recommendRemark;
	}
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
    @Setter
	public static class AssetBankBo extends AbstractSerializable {
		private static final long serialVersionUID = -5118822692115893471L;
		/** 轻资产资方资金包 **/
		private String assetId ;
		/** 轻资产资方Code **/
	    private String bank;
	    /** 轻资产资方中文名（例如：中邮消金） **/
	    private String bankName;
	    /** 轻资产资方中文名（例如：中邮消金） **/
	    private String assetName;
	    /** 可用额度 **/
	    @Builder.Default
	    private Integer availableLimit = 0;
	    /** 最小借款额 （分）**/
	    @Builder.Default
	    private Integer minLoanAmount = 50000;
	    /** 资方借款状态
	     * @see cn.caijiajia.lendengine.common.constant.BankStatusEnum
	     */
	    private String status;
	    /** 还款类型 **/
	    private String repayType;
	    /** 角标 **/
	    private String cornerMark;
	    /** 期数信息 **/
	    @Builder.Default
	    private List<StageBo> stageBos = new ArrayList<>();
	    /** 拒绝原因
	     *  例如：今日放款额度已用完，立即申请可获得更多其他资方额度
	     */
	    private String refuseReason;
	    /** 是否可用 **/
	    private boolean enable;
	    /** 账户类型
	     * 例如：TT_CASH
	     */
	    private String accountType;
	}
	
	public String getAssetBank() {
		return assetBank;
	}
	public void setAssetBank(String assetBank) {
		this.assetBank = assetBank;
	}
	public String getAssetProductId() {
		return assetProductId;
	}
	public void setAssetProductId(String assetProductId) {
		this.assetProductId = assetProductId;
	}
	public Integer getMinLend() {
		return minLend;
	}
	public void setMinLend(Integer minLend) {
		this.minLend = minLend;
	}
	public Integer getMaxLend() {
		return maxLend;
	}
	public void setMaxLend(Integer maxLend) {
		this.maxLend = maxLend;
	}
	public String getLendAccountType() {
		return lendAccountType;
	}
	public void setLendAccountType(String lendAccountType) {
		this.lendAccountType = lendAccountType;
	}
	public List<AssetBankBo> getBanksInfo() {
		return banksInfo;
	}
	public void setBanksInfo(List<AssetBankBo> banksInfo) {
		this.banksInfo = banksInfo;
	}
	public String getLoanAllow() {
		return loanAllow;
	}
	public void setLoanAllow(String loanAllow) {
		this.loanAllow = loanAllow;
	}
	public List<String> getResultNo() {
		return resultNo;
	}
	public void setResultNo(List<String> resultNo) {
		this.resultNo = resultNo;
	}
	public List<StageBo> getStageList() {
		return stageList;
	}
	public void setStageList(List<StageBo> stageList) {
		this.stageList = stageList;
	}
	public Integer getAvailableLimit() {
		return availableLimit;
	}
	public void setAvailableLimit(Integer availableLimit) {
		this.availableLimit = availableLimit;
	}

	public String getCouponId() {
		return couponId;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public void setCouponId(String couponId) {
		this.couponId = couponId;
	}

	public String getFundLendMode() {
		return fundLendMode;
	}

	public void setFundLendMode(String fundLendMode) {
		this.fundLendMode = fundLendMode;
	}

	public String getRouteBizSerial() {
		return routeBizSerial;
	}

	public void setRouteBizSerial(String routeBizSerial) {
		this.routeBizSerial = routeBizSerial;
	}

	public Indicator getCanUseEquity() {
		return canUseEquity;
	}

	public void setCanUseEquity(Indicator canUseEquity) {
		this.canUseEquity = canUseEquity;
	}
}
