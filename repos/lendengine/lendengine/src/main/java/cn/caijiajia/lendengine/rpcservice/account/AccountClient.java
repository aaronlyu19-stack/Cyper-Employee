package cn.caijiajia.lendengine.rpcservice.account;

import cn.caijiajia.accounts.common.req.AccountItemReq;
import cn.caijiajia.accounts.common.req.AccountsReq;
import cn.caijiajia.accounts.common.resp.AccountsResp;
import cn.caijiajia.accounts.feignclient.AccountFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;

/**
 * 账号请求处理
 *
 * @author 付晓飞
 * @date 2023/6/1 2:42 下午
 */
@Service
public class AccountClient {

    /**
     * 降额通过场景编码及数据key
     */
    public static final String REDUCE_LEND_AMOUNT_BIZ_CODE = "reduceLendAmount";
    public static final String REDUCE_LEND_APPLY_PRINCIPAL_KEY = "applyPrincipal";
    public static final String REDUCE_LEND_ACTUAL_LEND_AMOUNT_KEY = "actualLendAmount";
    /**
     * 常量
     */
    private final String PLAT_FORM = "shuhe";
    private final String DOMAIN = "loan";
    @Autowired
    private AccountFeignClient accountFeignClient;

    /**
     * 账户系统批量账户校验接口
     *
     * @param uid
     * @param bizSerial
     * @param bizCode
     * @return
     */
    public AccountsResp batchValidateTrade(String uid, String accountType, String bizSerial, String bizCode, Map<String, String> data) {
        AccountsReq req = new AccountsReq();
        req.setUid(uid);
        req.setBizSerial(bizSerial);
        req.setBizCode(bizCode);
        req.setPlatform(PLAT_FORM);
        req.setDomain(DOMAIN);
        AccountItemReq accountItemReq = new AccountItemReq();
        accountItemReq.setAccountType(accountType);
        accountItemReq.setAccountBizData(data);
        req.setAccountItemReqs(Arrays.asList(accountItemReq));
        return accountFeignClient.batchValidateTrade(req);
    }


}
