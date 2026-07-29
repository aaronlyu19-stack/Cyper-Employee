package cn.caijiajia.payment.bo.allinpay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class AllinPayContractQueryResp {

    @JSONField(name = "INFO")
    private AllinInfoResp allinInfoResp;

    @JSONField(name = "QAGRRSP")
    private QAgrRsp qAgrRsp;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class QAgrRsp {

        @JSONField(name = "QAGRDETAIL")
        private QAgrDetail qAgrDetail;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public static class QAgrDetail{
            @JSONField(name = "MERCHANT_ID")
            private String merchantId;

            @JSONField(name = "AGRMNO")
            private String agrmno;

            @JSONField(name = "BANK_CODE")
            private String bankCode;

            @JSONField(name = "ACCOUNT_NO")
            private String accountNo;

            @JSONField(name = "STATUS")
            private String status;
        }
    }
}
