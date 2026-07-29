package cn.caijiajia.payment.bo.allinpay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class AllInPayResp {

    @JSONField(name = "INFO")
    private Info info;

    @JSONField(name = "FASTTRXRET")
    private Fasttrxret fasttrxret;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Info{

        @JSONField(name = "TRX_CODE")
        private String trxCode;

        @JSONField(name = "VERSION")
        private String version;

        @JSONField(name = "DATA_TYPE")
        private String dataType;

        @JSONField(name = "REQ_SN")
        private String reqSn;

        @JSONField(name = "RET_CODE")
        private Integer retCode;

        @JSONField(name = "ERR_MSG")
        private String errMsg;

        @JSONField(name = "SIGNED_MSG")
        private String signedMsg;
    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Fasttrxret {

        @JSONField(name = "RET_CODE")
        private Integer retCode;

        @JSONField(name = "SETTLE_DAY")
        private String settleDay;

        @JSONField(name = "ERR_MSG")
        private String errMsg;

        @JSONField(name = "ACCT_SUFFIX")
        private String acctSuffix;

    }
}
