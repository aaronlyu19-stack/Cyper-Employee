package cn.caijiajia.fundcore.bo.ycbo.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 授信信息
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 18:05
 * @Version 1.0
 **/
@Getter
@Setter
public class CreditQueryRequest extends BaseRequest<CreditQueryRequest.CreditQueryReqBo> {


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

    @Getter
    @Setter
    @Builder
    public static class CreditQueryReqBo {

        /**
         * 授信时的申请号
         */
        private String tradeFlowNo;

        /**
         * 进件渠道
         */
        private String channel;

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }
}
