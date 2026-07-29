package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.debitaccount.common.constant.OpenAccountTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by gyk
 */
@Component
public class DebitAccountDelegator {

    @Autowired
    private DebitAccountFeignClient feignClient;

    /**
     * 开户 by WEBANK
     */
    public void openAccountByWEBANK(String vcode, String mobile, String seqNo, String cardId, OpenAccountTypeEnum openAccountType, String accountType) {
        Map<String, String> params = new HashMap<>();
        params.put("vcode", vcode);
        params.put("mobile", mobile);
        params.put("seqNo", seqNo);
        params.put("cardId", cardId);
        params.put("bank", accountType);
        params.put("openAccountType", openAccountType == null ? null : openAccountType.name());
        feignClient.openAccountByWEBANK(params);
    }
}
