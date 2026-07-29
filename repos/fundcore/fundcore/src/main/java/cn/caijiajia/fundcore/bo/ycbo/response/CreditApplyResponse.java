package cn.caijiajia.fundcore.bo.ycbo.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 授信申请返回报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 11:40
 * @Version 1.0
 **/
@Getter
@Setter
public class CreditApplyResponse extends BaseResponse<CreditApplyResponse.CreditApplyRespBo> {


    @Getter
    @Setter
    public static class CreditApplyRespBo {
        /**
         * 授信是否通过
         * Y-通过
         * N-不通过
         */
        private String isPass;
        /**
         * 授信不通过原因
         */
        private String reason;

        /**
         * 授信合同编号
         */
        private String contractNo;

        /**
         * 终审额度（单位：元）
         */
        private BigDecimal finalLimit;

    }
}
