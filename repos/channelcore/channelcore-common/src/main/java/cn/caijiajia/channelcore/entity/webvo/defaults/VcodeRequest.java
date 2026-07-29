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
public class VcodeRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -2063573875315918067L;

	@NotBlank
    private String mobileNo;

    @NotBlank
    private String type;
}
