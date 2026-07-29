package cn.sunline.cls.own.service.api.tfb.proto;


import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 客户产品标签更新
 * @author LHG
 *
 */
@ApiModel("客户产品标签更新请求对象")
public class TFBUserProductTagReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	
	@NotNull(message = "用户借款产品标签信息结构体不能为空")
	@Valid
	@JsonProperty
	@ApiModelProperty(value="用户借款产品标签信息结构体")
	private List<UserProductTag> userProductTagList;


	public List<UserProductTag> getUserProductTagList() {
		return userProductTagList;
	}

	public void setUserProductTagList(List<UserProductTag> userProductTagList) {
		this.userProductTagList = userProductTagList;
	}
	

}
