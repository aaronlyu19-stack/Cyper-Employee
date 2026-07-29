package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignDownloadRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 132654421140788716L;

	private String uid;

	private String contractNo;

	private String sceneCode;

	private String orderNo;
}
