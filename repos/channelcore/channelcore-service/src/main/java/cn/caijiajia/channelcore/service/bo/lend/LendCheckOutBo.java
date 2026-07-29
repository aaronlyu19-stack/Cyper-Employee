package cn.caijiajia.channelcore.service.bo.lend;

import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
import com.google.common.collect.Lists;

import java.util.List;

public class LendCheckOutBo extends AbstractSerializable {
	private static final long serialVersionUID = -7949156241369802505L;
    /** 是否能借款 **/
	private boolean canLoan = true;
	/** 不能借款原因 **/
	private RejectReasonEnum reason;
	/** 不能借款描述 **/
	private String rejectDes;
	/** 支持的期数  **/
	private List<Integer> periods = Lists.newArrayList(12,6,3);
	/** 授信金额 **/
	private Integer limit;
	/** 单笔最小可借金额（分） **/
    private Integer minAmount = 50000;
    /** 单笔最大可借金额（分） **/
    private Integer maxAmount = 0;
    /** 可用额度 **/
    private Integer availableLimit = 0;
	/**
	 * 管制天数
	 * reason = BLOCKED 且 blockDays<= 0 则永久管制
	 */
	private Integer blockDays;
	/**
	 * 管制码失效时间
	 */
	private Long blockExpireTime;

	public boolean isCanLoan() {
		return canLoan;
	}
	public void setCanLoan(boolean canLoan) {
		this.canLoan = canLoan;
	}
	public RejectReasonEnum getReason() {
		return reason;
	}
	public void setReason(RejectReasonEnum reason) {
		this.reason = reason;
	}
	public String getRejectDes() {
		return rejectDes;
	}
	public void setRejectDes(String rejectDes) {
		this.rejectDes = rejectDes;
	}
	public List<Integer> getPeriods() {
		return periods;
	}
	public void setPeriods(List<Integer> periods) {
		this.periods = periods;
	}
	public Integer getLimit() {
		return limit;
	}
	public void setLimit(Integer limit) {
		this.limit = limit;
	}
	public Integer getMinAmount() {
		return minAmount;
	}
	public void setMinAmount(Integer minAmount) {
		this.minAmount = minAmount;
	}
	public Integer getMaxAmount() {
		return maxAmount;
	}
	public void setMaxAmount(Integer maxAmount) {
		this.maxAmount = maxAmount;
	}
	public Integer getAvailableLimit() {
		return availableLimit;
	}
	public void setAvailableLimit(Integer availableLimit) {
		this.availableLimit = availableLimit;
	}
	public Integer getBlockDays() {
		return blockDays;
	}

	public void setBlockDays(Integer blockDays) {
		this.blockDays = blockDays;
	}

	public Long getBlockExpireTime() {
		return blockExpireTime;
	}

	public void setBlockExpireTime(Long blockExpireTime) {
		this.blockExpireTime = blockExpireTime;
	}
}
