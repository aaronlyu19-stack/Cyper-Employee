package cn.caijiajia.fundcore.bo.ycbo.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * @Description: 信托计划
 * @Author: zhanghua
 * @CreateDate: 2019/4/15 1:59 PM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/4/15 1:59 PM
 * @UpdateRemark:
 * @Version: 1.0
 */
@Setter
@Getter
public class TrustPlanRequest
        extends BaseRequest<TrustPlanRequest.TrustPlanReqBo> {


    /**
     * 还款计划试算业务数据
     */
    @Getter
    @Setter
    @Builder
    public static class TrustPlanReqBo {

        /**
         * 进件通道
         */
        private String channel;

        /**
         * 额度品种代码
         */
        private String loanType;

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }

}
