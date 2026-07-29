package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignDownloadResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 13261234113211356L;

	/** 协议内容 Base64加密协议内容 */
	private String contract;

}
