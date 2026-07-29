package cn.caijiajia.channelcore.difference.zhx.entity.mqdto.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ZhxRepayResultPushNotifyBody extends RestFulRequestBody {
	private static final long serialVersionUID = 1L;
	/** 融担前置UID（必填） **/
	private String userid;
	/** 渠道（必填） **/
	private String channel;
    ////////////// TODO 根据需求自己补充字段
}
