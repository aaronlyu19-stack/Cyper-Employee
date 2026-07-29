package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.domain.bo.base.BaseTransResult;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MerchPayResultQueryOutput extends BaseTransResult {

    public void mapTransLogInfo2This(TransLogInfo transLogInfo) {
        setTransResultStatusEnum(transLogInfo.getResult());
        setThirdPartyCode(String.valueOf(transLogInfo.getCode()));
        setThirdPartySerial(transLogInfo.getThirdPartySerial());
        setThirdPartyMessage(transLogInfo.getMessage());
    }

}
