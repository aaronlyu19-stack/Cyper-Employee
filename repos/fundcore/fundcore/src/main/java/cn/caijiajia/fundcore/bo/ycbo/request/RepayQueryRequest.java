package cn.caijiajia.fundcore.bo.ycbo.request;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 还款结果查询
 * @Author: zhanghua
 * @CreateDate: 2019/5/10 10:37 AM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/5/10 10:37 AM
 * @UpdateRemark:
 * @Version: 1.0
 */
public class RepayQueryRequest extends BaseRequest<RepayQueryRequest.CreditRepayQueryReqBo> {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreditRepayQueryReqBo {
        /**
         * 还款交易流水号
         */
        private String tradeFlowNo;
        /**
         * 还款交易流水号
         */
        private String channel;


    }
}
