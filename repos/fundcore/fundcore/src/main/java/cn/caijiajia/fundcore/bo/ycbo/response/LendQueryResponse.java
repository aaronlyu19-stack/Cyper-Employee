package cn.caijiajia.fundcore.bo.ycbo.response;

import lombok.Getter;
import lombok.Setter;

/**
 * 粤财放款结果查询返回报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 18:00
 * @Version 1.0
 **/
@Getter
@Setter
public class LendQueryResponse extends BaseResponse<LendQueryResponse.LendQueryRespBo> {


    @Getter
    @Setter
    public static class LendQueryRespBo {
        /**
         * 状态
         * SUCCESS-成功
         * WAIT-处理中
         * FAIL-失败
         */
        private String status;

        /**
         * 起息日
         */
        private String valueDate;

        /**
         * 失败原因
         */
        private String reason;

        /**
         * 借据号
         */
        private String loanNo;

    }

}
