package cn.caijiajia.fundcore.bo.ycbo.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 放款结果查询请求报文类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 18:05
 * @Version 1.0
 **/
@Getter
@Setter
public class LendQueryRequest extends BaseRequest<LendQueryRequest.LendQueryReqBo> {


    @Getter
    @Setter
    @Builder
    public static class LendQueryReqBo {

        /**
         * 放款时用的交易流水号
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
