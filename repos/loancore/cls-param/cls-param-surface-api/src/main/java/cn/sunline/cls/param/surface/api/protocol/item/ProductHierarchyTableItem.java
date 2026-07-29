package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

public class ProductHierarchyTableItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private String hierarchyTableCd;
	private String hierarchyTableName;
	private String hierarchy_description;
	private String bnpListData;
	private String hierarchyListData;
	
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
	public String getHierarchy_description() {
		return hierarchy_description;
	}
	public void setHierarchy_description(String hierarchy_description) {
		this.hierarchy_description = hierarchy_description;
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

