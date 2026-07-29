package cn.caijiajia.channelcore.difference.eleme.entity.webvo.login;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElemeLoginResponse extends RestFulResponseBody {
	private static final long serialVersionUID = -2697255193850505426L;

	/** 免密入口地址 **/
	private String url ;
}
