package cn.sunline.cls.base.service.delegator;

import cn.caijiajia.accounts.common.req.ValidateTradeReq;
import cn.caijiajia.accounts.common.resp.AccountsResp;
import cn.caijiajia.accounts.feignclient.AccountFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 对接账户平台相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/9
 */
@Component("loanCoreAccountsDelegator")
public class AccountsDelegator {

    @Autowired
    private AccountFeignClient accountFeignClient;

    /**
     * 放款账户层面交易
     *
     * @param req
     * @return
     */
    public AccountsResp validateTrade(ValidateTradeReq req) {
        return accountFeignClient.validateTrade(req);
    }
}
