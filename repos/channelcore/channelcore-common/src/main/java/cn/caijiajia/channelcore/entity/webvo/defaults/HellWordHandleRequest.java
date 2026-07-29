package cn.caijiajia.channelcore.entity.webvo.defaults;

import javax.validation.constraints.NotBlank;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;

public class HellWordHandleRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -6455402189505542248L;
	@NotBlank(message="姓名不能为空")
	private String name ;
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	
}
