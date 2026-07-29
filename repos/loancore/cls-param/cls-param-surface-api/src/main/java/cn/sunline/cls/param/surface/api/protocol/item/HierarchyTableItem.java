package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

public class HierarchyTableItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private String hierarchyTableCd;
	private String hierarchyTableName;
	private String description;
	private String productCdInput;
	private String bnpMap;
	private String bnpListData;
	private String hierarchyMap;
	private String hierarchyListData;
	
	
	public String getHierarchyMap() {
		return hierarchyMap;
	}
	public void setHierarchyMap(String hierarchyMap) {
		this.hierarchyMap = hierarchyMap;
	}
	public String getBnpMap() {
		return bnpMap;
	}
	public void setBnpMap(String bnpMap) {
		this.bnpMap = bnpMap;
	}
	public String getHierarchyTableCd() {
		return hierarchyTableCd;
	}
	public void setHierarchyTableCd(String hierarchyTableCd) {
		this.hierarchyTableCd = hierarchyTableCd;
	}
	public String getHierarchyTableName() {
		return hierarchyTableName;
	}
	public void setHierarchyTableName(String hierarchyTableName) {
		this.hierarchyTableName = hierarchyTableName;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	
	public String getProductCdInput() {
		return productCdInput;
	}
	public void setProductCdInput(String productCdInput) {
		this.productCdInput = productCdInput;
	}
	public String getBnpListData() {
		return bnpListData;
	}
	public void setBnpListData(String bnpListData) {
		this.bnpListData = bnpListData;
	}
	public String getHierarchyListData() {
		return hierarchyListData;
	}
	public void setHierarchyListData(String hierarchyListData) {
		this.hierarchyListData = hierarchyListData;
	}
	
}

