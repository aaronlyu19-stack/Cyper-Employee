package cn.sunline.cls.base.facility.opr;

import java.io.Serializable;

public class ClsFiveCategoriesVo implements Serializable{

	private static final long serialVersionUID = 1L;

	private Long id;
    
    private String org;
    
    private Integer normal;
    
    private Integer focus;
    
    private Integer secondary;
    
    private Integer suspicious;
    
    private Integer loss;
    
    private String productCd;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOrg() {
		return org;
	}

	public void setOrg(String org) {
		this.org = org;
	}

	public Integer getNormal() {
		return normal;
	}

	public void setNormal(Integer normal) {
		this.normal = normal;
	}

	public Integer getFocus() {
		return focus;
	}

	public void setFocus(Integer focus) {
		this.focus = focus;
	}

	public Integer getSecondary() {
		return secondary;
	}

	public void setSecondary(Integer secondary) {
		this.secondary = secondary;
	}

	public Integer getSuspicious() {
		return suspicious;
	}

	public void setSuspicious(Integer suspicious) {
		this.suspicious = suspicious;
	}

	public Integer getLoss() {
		return loss;
	}

	public void setLoss(Integer loss) {
		this.loss = loss;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}
    
    
}
