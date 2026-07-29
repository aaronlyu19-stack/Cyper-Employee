package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

/** 
* 刷新参数实体 ：RefreshParamController 中使用
* @ClassName RefreshParamItem 
* @date 2019年9月9日 下午4:00:24 
* @author chify
*/
public class RefreshParamItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	  /** 
	 * org: 机构编号
	 * @since JDK 1.8
	 */  
	private String org;
	  /** 
	 * artifactId: 子模块
	 * @since JDK 1.8
	 */  
	private String artifactId;
	  /** 
	 * dcn: DCN编号
	 * @since JDK 1.8
	 */  
	private String dcn;
	public String getOrg() {
		return org;
	}
	public void setOrg(String org) {
		this.org = org;
	}
	public String getArtifactId() {
		return artifactId;
	}
	public void setArtifactId(String artifactId) {
		this.artifactId = artifactId;
	}
	public String getDcn() {
		return dcn;
	}
	public void setDcn(String dcn) {
		this.dcn = dcn;
	}
	
	
}
