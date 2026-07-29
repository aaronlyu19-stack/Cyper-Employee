package cn.sunline.feignclient.model.tfd;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户信息</p>
 *  被引用服务列表:</br>
 *  {TFDSetupWithdrawReq}</br>
 * 
 * @author chenyy
 */
public class CustInfoFeign implements Serializable {
	private static final long serialVersionUID = -5592423256933774106L;
	
	@NotBlank(message="客户唯一标识[uid]不能为空")
	@Length(max=80, message="客户唯一标识]长度不能超过80位")
	@JsonProperty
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
