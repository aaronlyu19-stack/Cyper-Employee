package cn.caijiajia.fundcore.bo.ycbo.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 还款计划试算请求报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-09 13:51
 * @Version 1.0
 **/
@Getter
@Setter
public class TrialStageOrderRequest
        extends BaseRequest<TrialStageOrderRequest.TrialStageOrderReqBo> {


    /**
     * 还款计划试算业务数据
     */
    @Getter
    @Setter
    @Builder
    public static class TrialStageOrderReqBo {

        /**
         * 申请日期
         */
        private String applyDate;

        /**
         * 申请期限
         */
        private String applyTerm;

        /**
         * 期限类型
         */
        private String applyTermType;

        /**
         * 申请金额
         */
        private BigDecimal applyAmt;

        /**
         * 贷款品种码
         */
        private String loanType;

        /**
         * 借款年利率
         */
        private BigDecimal yearInterest;

        /**
         * 还款方式代码
         */
        private String repayTypeCode;

        /**
         * 还款间隔，固定1M(一个月)
         */
        private String repayFreq;

        /**
         * 还款日
         */
        private String dueDay;

        /**
         * 进件来源
         */
        private String channel;

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }

}
