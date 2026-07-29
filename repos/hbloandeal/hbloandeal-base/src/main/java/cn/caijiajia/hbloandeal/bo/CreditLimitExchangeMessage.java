package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.List;


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditLimitExchangeMessage {

    public List<CreditLimitMessage> creditLimitChangesDoms;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditLimitMessage{

        private String uid;

        private String bizSerial;

        private String businessType;

        private String branchType;

        private String creditLimit;

        private Integer availableLimit;

        private Integer adjustLimit;

        private Object expiredDate;

        private String event;


    }
}
