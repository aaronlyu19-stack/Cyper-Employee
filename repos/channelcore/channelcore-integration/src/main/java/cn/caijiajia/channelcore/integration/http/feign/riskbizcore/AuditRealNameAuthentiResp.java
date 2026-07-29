package cn.caijiajia.channelcore.integration.http.feign.riskbizcore;

import java.util.Arrays;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AuditRealNameAuthentiResp {
	/** 流水号 **/
	private String bizSerialNo;
	/** 审核结果(PASS|REJECT|AUDIT) **/
	@Builder.Default
	private String result = RealNameAutheResultEnum.REJECT.name();
	/** 身份证手机号合并md5 **/
	private String uid;
	/** 拒绝原因 **/
	private String reason;
	
	/**
	 * 审核中
	 * @return
	 */
	public boolean isAuditing() {
		return Arrays.asList(RealNameAutheResultEnum.AUDIT.name(),RealNameAutheResultEnum.MANUAL.name())
				.contains(this.getResult());
	}
	
	public boolean isReject() {
		return RealNameAutheResultEnum.REJECT.name().equals(this.getResult());
	}
}
