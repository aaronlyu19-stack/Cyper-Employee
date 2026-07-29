package cn.caijiajia.fundcore.bo.ycbo.response;

import com.alibaba.fastjson.JSONObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @Description: 贷款支用响应
 * @Author: zhanghua
 * @CreateDate: 2019/4/15 2:01 PM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/4/15 2:01 PM
 * @UpdateRemark:
 * @Version: 1.0
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class CreditDisburseResponse
        extends BaseResponse<CreditDisburseResponse.TrustPlanResBo> {

    /**
     * 贷款支用
     */
    @Getter
    @Setter
    public static class TrustPlanResBo {

        /**
         * 授信额度
         */
        private BigDecimal creditLimit;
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
         * 借据号
         */
        private String status;

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }
}
