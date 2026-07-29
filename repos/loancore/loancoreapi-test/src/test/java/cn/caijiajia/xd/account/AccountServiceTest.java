package cn.caijiajia.xd.account;

import cn.caijiajia.PrepareDataUtil;
import cn.caijiajia.loancore.common.req.AccountOpenReq;
import cn.caijiajia.loancore.common.resp.AccountOpenResp;
import cn.caijiajia.loancore.component.service.AccountService;
import cn.caijiajia.xd.XdBaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.DataFileUtil.readFile;

/**
 * <pre>
 * 信贷账户测试
 * </pre>
 * Created by wangtaotao on 2024/9/17.
 */
public class AccountServiceTest extends XdBaseTest {

    @Autowired
    private PrepareDataUtil prepareServiceTest;
    @Autowired
    private AccountService accountService;


    /**
     * 信贷开户
     */
    @Test
    public void openAccount() {
        prepareServiceTest.initSystemStatus();
        prepareServiceTest.initAccountConfig();
        final AccountOpenReq accountOpenReq = readFile("account/account_open.json", AccountOpenReq.class);
        AccountOpenResp accountOpenResp = accountService.openAccount(accountOpenReq);
        Assert.assertNotNull(accountOpenResp.getAccountNo());
    }

    @Override
    protected void mock() {

    }
}
