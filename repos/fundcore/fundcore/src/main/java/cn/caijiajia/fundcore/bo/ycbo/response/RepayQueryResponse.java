package cn.caijiajia.fundcore.bo.ycbo.response;

import lombok.Getter;
import lombok.Setter;

/**
 * @Description: 还款结果查询响应结果
 * @Author: zhanghua
 * @CreateDate: 2019/5/10 10:40 AM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/5/10 10:40 AM
 * @UpdateRemark:
 * @Version: 1.0
 */
@Getter
@Setter
public class RepayQueryResponse extends BaseResponse<RepayQueryResponse.CreditRepayQueryResBo> {

    @Getter
    @Setter
    public static class CreditRepayQueryResBo {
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
