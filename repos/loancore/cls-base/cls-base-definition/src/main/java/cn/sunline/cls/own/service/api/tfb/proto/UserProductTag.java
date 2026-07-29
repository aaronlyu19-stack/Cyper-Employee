package cn.sunline.cls.own.service.api.tfb.proto;





import org.hibernate.validator.constraints.NotBlank;

import io.swagger.annotations.ApiModelProperty;

public class UserProductTag {
	
	@ApiModelProperty("用户id")
	@NotBlank(message="用户id不能为空")
	private String uid;
	
	@ApiModelProperty(value="产品组编号")
	@NotBlank(message = "产品组不能为空")
	private String productGroupCd;
	
	
	@NotBlank(message = "业务类型不能为空")
	@ApiModelProperty(value="业务类型")
	private String businessType;
	
	@NotBlank(message = "产品编码不能为空")
	@ApiModelProperty(value="产品编码")
	private String productCd;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	} 
	
	
}
