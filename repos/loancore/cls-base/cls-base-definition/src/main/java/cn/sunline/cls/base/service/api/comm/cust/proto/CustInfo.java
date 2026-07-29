package cn.sunline.cls.base.service.api.comm.cust.proto;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 客户信息</p>
 *  被引用服务列表:</br>
 *  {TFDSetupWithdrawReq}</br>
 * 
 * @author chenyy
 */
@ApiModel(value="客户信息")
public class CustInfo implements Serializable {
	private static final long serialVersionUID = -5592423256933774106L;
	
	@NotBlank(message="客户唯一标识[uid]不能为空")
	@Length(max=80, message="客户唯一标识]长度不能超过80位")
	@JsonProperty
	@ApiModelProperty(value="客户唯一标识")
	private String uid;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
}
