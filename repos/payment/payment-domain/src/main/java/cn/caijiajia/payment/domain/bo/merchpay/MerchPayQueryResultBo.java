package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.domain.bo.base.BaseTransResult;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import lombok.*;

/**
 * 代扣查询结果
 *
 * @date 2021-10-31 16:54
 */
@Setter
@Getter
public class MerchPayQueryResultBo extends BaseTransResult {

    public void transLogInfo2ThisForResult(TransLogInfo transLogInfo) {
        setTransResultStatusEnum(transLogInfo.getResult());
        setThirdPartyCode(String.valueOf(transLogInfo.getCode()));
        setThirdPartySerial(transLogInfo.getThirdPartySerial());
        setThirdPartyMessage(transLogInfo.getMessage());
    }

}
