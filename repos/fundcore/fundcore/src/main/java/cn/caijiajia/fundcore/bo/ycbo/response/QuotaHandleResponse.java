package cn.caijiajia.fundcore.bo.ycbo.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 粤财额度支用返回报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 15:49
 * @Version 1.0
 **/
@Getter
@Setter
public class QuotaHandleResponse extends BaseResponse<QuotaHandleResponse.QuotaHandleRespBo> {


    @Getter
    @Setter
    public static class QuotaHandleRespBo {
        /**
         * 授信额度
         */
        private BigDecimal creditLimit;

        /**
         * 申请流水号
         */
        private String applyNo;

        /**
         * 可用额度
         */
        private BigDecimal availLimit;

        /**
         * 本次支取额度
         */
        private BigDecimal useLimit;

        /**
         * 借据号
         */
        private String loanNo;
        /**
         * 状态
         * SUCCESS-成功
         * WAIT-处理中
         * FAIL-失败
         */
        private String status;

    }

}
