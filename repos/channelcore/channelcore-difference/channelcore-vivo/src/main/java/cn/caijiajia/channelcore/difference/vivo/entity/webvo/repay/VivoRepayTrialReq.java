package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoRepayTrialReq extends RestFulRequestBody {
	private static final long serialVersionUID = 4207302098536794721L;

    List<RepayTrialRequestInfo> repayTrialRequestInfos;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
	public static class RepayTrialRequestInfo{
        @NotBlank
        private String userId;

        @NotBlank
        private String thirdOrderNo;

        private String periodNos;
    }



}
