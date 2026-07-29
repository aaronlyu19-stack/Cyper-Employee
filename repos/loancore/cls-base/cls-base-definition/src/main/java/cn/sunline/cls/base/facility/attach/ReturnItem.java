package cn.sunline.cls.base.facility.attach;

import java.math.BigDecimal;
import java.util.List;

/** 
 * 退货Attach结构体
 * 
 * @author Lisy
 * @date 2017年3月28日
 * @version 1.0 
 */
public class ReturnItem {
	/**
	 * 退货金额
	 */
	private BigDecimal returnAmt;

	private Long shoppingListId;

	private List<Long> shoppingItemList;
	/**
	 * 灵活还款节省费用
	 */
	private BigDecimal flexReduceAmt;
	
	public BigDecimal getReturnAmt() {
		return returnAmt;
	}

	public void setReturnAmt(BigDecimal returnAmt) {
		this.returnAmt = returnAmt;
	}

	public BigDecimal getFlexReduceAmt() {
		return flexReduceAmt;
	}

	public void setFlexReduceAmt(BigDecimal flexReduceAmt) {
		this.flexReduceAmt = flexReduceAmt;
	}

	public Long getShoppingListId() {
		return shoppingListId;
	}

	public void setShoppingListId(Long shoppingListId) {
		this.shoppingListId = shoppingListId;
	}

	public List<Long> getShoppingItemList() {
		return shoppingItemList;
	}

	public void setShoppingItemList(List<Long> shoppingItemList) {
		this.shoppingItemList = shoppingItemList;
	}
}
