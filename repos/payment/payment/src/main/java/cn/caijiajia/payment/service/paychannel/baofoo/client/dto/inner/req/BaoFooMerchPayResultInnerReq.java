package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaoFooMerchPayResultInnerReq {

    @JSONField(name = "trans_content")
    private TransContent transContent;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransContent {

        @JSONField(name = "trans_reqDatas")
        private List<TransReqDataList> transReqDataLists;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransReqDataList {

        @JSONField(name = "trans_reqData")
        private List<TransReqData> transReqDatas;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransReqData {

        /**
         * 商户订单号
         * <p>
         * 商户提交的订单编号
         */
        @JSONField(name = "trans_no")
        private String transNo;

    }
}
