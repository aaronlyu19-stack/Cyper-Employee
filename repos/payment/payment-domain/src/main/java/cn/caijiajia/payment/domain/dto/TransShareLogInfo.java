package cn.caijiajia.payment.domain.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @date 2021-09-27 18:16
 */
@Setter
@Getter
public class TransShareLogInfo {

    private Integer id;

    private String uid;

    private String memberId;

    private String transSerial;

    private String thirdPartyChannel;

    private String realChannel;

    private String bizCode;

    private Date merchDate;

    private String merchSerial;

    private String shareMemberId;

    private Integer shareAmount;

    private String shareStatus;

    private String shareReconStatus;

    private String thirdPartyResult;

    private ThirdPartyResult thirdPartyResultJson;

    private Date createdAt;

    private Date updatedAt;

    public TransShareLogInfo.ThirdPartyResult fetchThirdPartyResultJson() {
        if (thirdPartyResultJson == null) {
            thirdPartyResultJson = new TransShareLogInfo.ThirdPartyResult();
        }
        return thirdPartyResultJson;
    }

    /**
     * 扩展参数
     */
    @Data
    public static class ThirdPartyResult {

        /**
         * 支付渠道分账流水号
         */
        private String thirdPartySerial;

        /**
         * 当前分账交易对应的代扣交易流水号
         */
        private String userPayThirdPartySerial;

    }
}
