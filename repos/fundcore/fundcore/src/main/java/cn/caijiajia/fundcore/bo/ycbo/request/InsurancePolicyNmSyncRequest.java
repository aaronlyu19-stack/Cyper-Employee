package cn.caijiajia.fundcore.bo.ycbo.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 保单号同步请求报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 19:34
 * @Version 1.0
 **/
@Getter
@Setter
public class InsurancePolicyNmSyncRequest
        extends BaseRequest<InsurancePolicyNmSyncRequest.InsurancePolicyNmSyncReqBo> {


    @Getter
    @Setter
    @Builder
    public static class InsurancePolicyNmSyncReqBo {
        /**
         * 进件渠道
         */
        private String channel;
        /**
         * 借据编号
         */
        private String loanNo;

        /**
         * 保单号
         */
        private String policyNo;

    }

}
