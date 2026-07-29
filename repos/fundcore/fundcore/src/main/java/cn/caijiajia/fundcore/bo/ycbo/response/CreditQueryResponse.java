package cn.caijiajia.fundcore.bo.ycbo.response;

import com.alibaba.fastjson.JSONObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @Description: 授信响应结果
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
public class CreditQueryResponse
        extends BaseResponse<CreditQueryResponse.CreditQueryResBo> {

    /**
     * 授信响应结果
     */
    @Getter
    @Setter
    public static class CreditQueryResBo {
        /**
         * 授信是否通过
         * 枚举值：
         * SUCCESS-成功
         * WAIT-处理中
         * FAIL-失败
         */
        private String status;
        /**
         * 授信不通过原因
         */
        private String reason;
        /**
         * 授信合同编号
         */
        private String contractNo;


        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }
}
