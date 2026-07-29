package cn.caijiajia.payment.bo.allinpay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2018-06-20 上午11:53
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AllinFagrcretResp {

    @JSONField(name = "RET_CODE")
    private String retCode;

    @JSONField(name = "ERR_MSG")
    private String errMsg;

    @JSONField(name = "AGRMNO")
    private String agrmNo;

}
