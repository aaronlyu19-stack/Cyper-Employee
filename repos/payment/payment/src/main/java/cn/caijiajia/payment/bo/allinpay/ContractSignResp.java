package cn.caijiajia.payment.bo.allinpay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class ContractSignResp {

    @JSONField(name = "INFO")
    private AllinInfoResp info;

    @JSONField(name = "FAGRCRET")
    private AllinFagrcretResp fagrcRet;
}
