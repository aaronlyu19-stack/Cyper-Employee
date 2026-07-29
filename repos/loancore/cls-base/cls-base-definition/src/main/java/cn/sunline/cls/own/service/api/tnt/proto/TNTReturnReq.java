/**
 * 
 */
package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 退货试算
 * 
 * @author Lisy
 * @date 2017年3月21日
 * @version 1.0 
 */
public class TNTReturnReq extends AdvanceTrialReq{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 商品订单编号
	 */
	@NotNull(message="退货商品订单编号不能为空")
	@JsonProperty
	private String shoppingListid;
	
	/**
	 * 商品列表
	 */
	@JsonProperty
	private List<String> shoppingItemList;
	
	/**
	 * 退货金额
	 */
	@NotNull(message="退货金额[returnAmt]不能为空")
	@DecimalMin(value="0", inclusive=false, message="退货金额[returnAmt]必须大于0")
	@Digits(integer=15, fraction=2)
	@JsonProperty
	private BigDecimal returnAmt;
	
	public String getShoppingListid() {
		return shoppingListid;
	}

	public List<String> getShoppingItemList() {
		return shoppingItemList;
	}

	public void setShoppingListid(String shoppingListid) {
		this.shoppingListid = shoppingListid;
	}

	public void setShoppingItemList(List<String> shoppingItemList) {
		this.shoppingItemList = shoppingItemList;
	}

	public BigDecimal getReturnAmt() {
		return returnAmt;
	}

	public void setReturnAmt(BigDecimal returnAmt) {
		this.returnAmt = returnAmt;
	}
}
