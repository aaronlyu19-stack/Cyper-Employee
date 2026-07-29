package cn.caijiajia.fundcore.bo.ycbo.response;

import lombok.Getter;
import lombok.Setter;

/**
 * @Description: 还款响应结果
 * @Author: zhanghua
 * @CreateDate: 2019/5/10 10:34 AM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/5/10 10:34 AM
 * @UpdateRemark:
 * @Version: 1.0
 */
@Getter
@Setter
public class RepayResponse extends BaseResponse<RepayResponse.CreditRepayResBo> {

    @Getter
    @Setter
    public static class CreditRepayResBo {
        /**
         * 状态
         */
        private String status;
        /**
         * 失败原因
         */
        private String reason;

    }
}
