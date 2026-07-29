package cn.sunline.cls.param.surface.api.protocol.item;

import cn.sunline.cls.param.enums.ProductGroupType;

import java.io.Serializable;
import java.util.Map;

public class ProductGroupItem implements Serializable {
	private static final long serialVersionUID = 1L;

	public String productGroupCd;
	public String productGroupName;
	public String description;
	private ProductGroupType productGroupType;
	public Map<String, String> productMap;

	public ProductGroupType getProductGroupType() {
		return productGroupType;
	}

	public void setProductGroupType(ProductGroupType productGroupType) {
		this.productGroupType = productGroupType;
	}

	public String getProductGroupCd() {
		return productGroupCd;
	}
	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}
	public String getProductGroupName() {
		return productGroupName;
	}
	public void setProductGroupName(String productGroupName) {
		this.productGroupName = productGroupName;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Map<String, String> getProductMap() {
		return productMap;
	}
	public void setProductMap(Map<String, String> productMap) {
		this.productMap = productMap;
	}
}