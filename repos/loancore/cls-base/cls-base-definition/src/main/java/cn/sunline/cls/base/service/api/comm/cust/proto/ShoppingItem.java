package cn.sunline.cls.base.service.api.comm.cust.proto;

import cn.sunline.cls.param.enums.ItemStatus;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import javax.validation.constraints.NotBlank;

import javax.validation.constraints.DecimalMin;
import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 商品信息
 * 被引用列表:</br>
 *  {ShoppingList}</br>
 *  
 * @author chenpengyu 13526652680
 * 2017年3月16日 下午3:42:07
 */
public class ShoppingItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 商品编号
	 */
	@NotBlank(message="商品编号[itemId]不能为空")
	@JsonProperty
	private String itemId;
	
	/**
	 * 商品品牌名称
	 */
	@JsonProperty
	private String itemBrand;
	
	/**
	 * 商品名称
	 */
	@NotBlank(message="商品名称[itemName]不能为空")
	@JsonProperty
	private String itemName;
	
	/**
	 * 商品一级品类
	 */
	@JsonProperty
	private String itemCategory1;
	
	/**
	 * 商品二级品类
	 */
	@JsonProperty
	private String itemCategory2;
	
	/**
	 * 商品三级品类
	 */
	@JsonProperty
	private String itemCategory3;
	
	/**
	 * 商品单价
	 */
	@DecimalMin(value="0", inclusive=false, message="商品单价[itemPrice]必须大于0")
	@JsonProperty
	private BigDecimal itemPrice;
	
	/**
	 * 商品件数
	 */
	@DecimalMin(value="0", inclusive=false, message="商品件数[itemPrice]必须大于0")
	@JsonProperty
	private Integer itemCnt;

	/**
	 * 商品状态
	 */
	@JsonProperty
	private ItemStatus itemStatus;
	
	
	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getItemBrand() {
		return itemBrand;
	}

	public void setItemBrand(String itemBrand) {
		this.itemBrand = itemBrand;
	}

	public String getItemCategory1() {
		return itemCategory1;
	}

	public void setItemCategory1(String itemCategory1) {
		this.itemCategory1 = itemCategory1;
	}

	public String getItemCategory2() {
		return itemCategory2;
	}

	public void setItemCategory2(String itemCategory2) {
		this.itemCategory2 = itemCategory2;
	}

	public String getItemCategory3() {
		return itemCategory3;
	}

	public void setItemCategory3(String itemCategory3) {
		this.itemCategory3 = itemCategory3;
	}

	public BigDecimal getItemPrice() {
		return itemPrice;
	}

	public void setItemPrice(BigDecimal itemPrice) {
		this.itemPrice = itemPrice;
	}

	public Integer getItemCnt() {
		return itemCnt;
	}

	public void setItemCnt(Integer itemCnt) {
		this.itemCnt = itemCnt;
	}

	public ItemStatus getItemStatus() {
		return itemStatus;
	}

	public void setItemStatus(ItemStatus itemStatus) {
		this.itemStatus = itemStatus;
	}
	
	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
}
