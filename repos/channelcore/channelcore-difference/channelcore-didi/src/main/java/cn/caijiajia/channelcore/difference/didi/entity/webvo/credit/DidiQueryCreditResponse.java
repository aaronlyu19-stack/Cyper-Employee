package cn.caijiajia.channelcore.difference.didi.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiQueryCreditResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 18501538437814289L;

    private String creditResult;//授信状态 1：通过 2：不通过 3：已受理，处理中

    private String creditId;

    private String applicationId;

    private CreditBizInfo creditInfo;

    private List<RefusalReason> refusalReasons;

    private String partnerRcFeature;

    private Map<String, Object> extendsInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditBizInfo {
        private Integer amount;
        private Integer interestRate;
        private Integer monthInterestRate;
        private Integer yearInterestRate;
        private Integer interestPenaltyRate;
        private String startDate;
        private String endDate;
        private String lockDownEndTime;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefusalReason {
        private String code;

        private String message;
    }

}
