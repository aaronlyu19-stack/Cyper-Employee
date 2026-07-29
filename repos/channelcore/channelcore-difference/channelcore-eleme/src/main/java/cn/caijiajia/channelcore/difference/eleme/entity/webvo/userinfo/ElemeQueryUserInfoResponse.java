package cn.caijiajia.channelcore.difference.eleme.entity.webvo.userinfo;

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
public class ElemeQueryUserInfoResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 18501538437814289L;

    private Integer status;

    private Integer creditLimit;

    private String limitType;

    private Integer remainLimit;

    private Integer usedLimit;

    private String limitExpireDate;

    private String repayDay;

    private String identity;

    private String limitUseErrStatus;

    private String limitUseErrDesc;

    private List<InterestRate> interestRateList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InterestRate {
        private String interestType;
        private String termNum;
        private Integer dayInterestRate;
        private Integer monthInterestRate;
        private Integer annualInterestRate;
        private Integer dayPenaltyRate;
        private Integer monthPenaltyRate;
        private Integer annualPenaltyRate;
    }

}
