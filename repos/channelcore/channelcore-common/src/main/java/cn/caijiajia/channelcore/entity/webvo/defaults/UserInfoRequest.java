package cn.caijiajia.channelcore.entity.webvo.defaults;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -2129167863297446497L;
	@NotBlank
    private String cuid;

}
