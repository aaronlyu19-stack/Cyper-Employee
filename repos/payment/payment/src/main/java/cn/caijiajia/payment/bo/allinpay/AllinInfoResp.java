package cn.caijiajia.payment.bo.allinpay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2018-06-20 上午10:28
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AllinInfoResp {

    @JSONField(name = "TRX_CODE")
    private String trxCode;

    @JSONField(name = "VERSION")
    private String version;

    @JSONField(name = "DATA_TYPE")
    private String dataType;

    @JSONField(name = "REQ_SN")
    private String reqSn;

    @JSONField(name = "RET_CODE")
    private String retCode;

    @JSONField(name = "ERR_MSG")
    private String errMsg;

    @JSONField(name = "SIGNED_MSG")
    private String signedMsg;
}
