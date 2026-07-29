package cn.caijiajia.channelcore.difference.zhongan.entity.mqdto;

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
public class ZhonganStsNotifyResponse extends RestFulResponseBody{
	private static final long serialVersionUID = -8404440887153668610L;

	/** requestId **/
	private String requestId;
	
	private Credentials credentials;
	
	private AssumedRoleUser assumedRoleUser;
	
	@Getter
	@Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
	public static class Credentials extends RestFulResponseBody{
		private static final long serialVersionUID = -7067605763107171920L;

		private String securityToken;
		
		private String accessKeySecret;
		
		private String accessKeyId;
		
		private String expiration;
	}
	
	@Getter
	@Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
	public static class AssumedRoleUser extends RestFulResponseBody{
		private static final long serialVersionUID = 8176994067176349135L;

		private String arn;
		
		private String assumedRoleId;
	}
}
