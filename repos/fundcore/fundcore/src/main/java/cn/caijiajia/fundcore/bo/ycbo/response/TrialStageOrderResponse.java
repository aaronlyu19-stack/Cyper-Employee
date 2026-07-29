package cn.caijiajia.fundcore.bo.ycbo.response;

import com.alibaba.fastjson.JSONObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 粤财还款计划试算返回报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-09 13:46
 * @Version 1.0
 **/
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class TrialStageOrderResponse
        extends BaseResponse<TrialStageOrderResponse.TrialStageOrderRespBo> {

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

    /**
     * 还款试算计划业务数据
     */
    @Getter
    @Setter
    public static class TrialStageOrderRespBo {

        /**
         * 还款总额
         */
        private BigDecimal totalAmount;

        /**
         * 利息总额
         */
        private BigDecimal totalInterest;

        /**
         * 还款计划数组
         */
        private List<Approve> approvearray;

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }

    /**
     * 还款计划
     */
    @Getter
    @Setter
    public static class Approve {

        /**
         * 期号
         */
        private Integer perdNo;

        /**
         * 到期还款日
         */
        private String dueDate;

        /**
         * 应归还本金
         */
        private BigDecimal principalAmt;

        /**
         * 应归还利息
         */
        private BigDecimal normInterest;

        /**
         * 应归还费用
         */
        private BigDecimal feeAmt;

        /**
         * 应归还期供
         */
        private BigDecimal perdTotalAmt;

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }
}
