package cn.caijiajia.fundcore.bo.ycbo.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 还款计划查询请求报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 12:00
 * @Version 1.0
 **/
@Getter
@Setter
public class RepayPlanQueryRequest
        extends BaseRequest<RepayPlanQueryRequest.RepayPlanQueryReqBo> {

    /**
     * 还款计划查询请求报文业务数据
     */
    @Getter
    @Setter
    @Builder
    public static class RepayPlanQueryReqBo {

        /**
         * 进件渠道
         */
        private String channel;

        /**
         * 借据号
         */
        private String loanNo;

    }
}
