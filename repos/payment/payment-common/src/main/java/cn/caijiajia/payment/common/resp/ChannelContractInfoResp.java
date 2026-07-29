package cn.caijiajia.payment.common.resp;

/**
 * @author GengZhuozhuo
 * @date 2020-02-09
 */

import lombok.*;

import java.util.Date;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ChannelContractInfoResp {

    private String uid;

    /**
     * 签约信息
     */
    private List<ContractInfo> contractInfoList;


    @Getter
    @Setter
    public static class ContractInfo {

        private String cardNo;

        /**
         * 支付渠道
         */
        private String thirdPartyChannel;

        /**
         * 签约渠道
         */
        private String thirdPartyContractChannel;

        /**
         * 签约时间，对应payment中update_at
         */
        private Date signAt;

        /**
         * 协议号
         */
        private String contractNo;

    }

}
