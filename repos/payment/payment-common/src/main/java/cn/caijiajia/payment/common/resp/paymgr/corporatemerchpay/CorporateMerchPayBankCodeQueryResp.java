package cn.caijiajia.payment.common.resp.paymgr.corporatemerchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.Set;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CorporateMerchPayBankCodeQueryResp {

    private Map<String, String> bankCodeMap;
    private Map<String, String> assetBankMap;
    private Set<String> bizCodeSet;

}
