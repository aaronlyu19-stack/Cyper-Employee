package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.VerifySession;
import cn.caijiajia.hbloandeal.bo.enjoylend.EnjoyLendHome;
import cn.caijiajia.hbloandeal.bo.legacy.CreditAmountInfoVoV2;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.legacy.CreditAmountInfoService;
import cn.caijiajia.hbloandeal.service.legacy.EnjoyLendHomeService;
import cn.caijiajia.hbloandeal.service.legacy.LegacyUserLimitService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.service.translog.TransLogCoreService;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loanproduct.common.Resp.LimitResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by Terry on 2019/11/7.
 */
@RestController
@RequestMapping("/legacy/api")
public class LegacyApiController {
    @Autowired
    private LegacyUserLimitService legacyUserLimitService;

    @Autowired
    private CreditAmountInfoService creditAmountInfoService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private EnjoyLendHomeService enjoyLendHomeService;

    @Autowired
    private TransLogCoreService transLogCoreService;

    @Autowired
    private Configs configs;

    /**
     * 获取我的总额度，可用额度
     *
     * @return
     */
    @RequestMapping(value = "/getMyTotalLimit", method = RequestMethod.GET)
    public LimitResp getLimitInfo() {
        if (configs.getLimitInfoSwitch() == 1) {
            return legacyUserLimitService.getLimitInfoV2(ParameterThreadLocal.getUid());
        }
        return legacyUserLimitService.getLimitInfo(ParameterThreadLocal.getUid());
    }

    /**
     * 我的额度 & 额度详情 v2
     * 客户端ios:1040003，android:100以上版本调用该接口
     *
     * @return
     */
    @VerifySession
    @RequestMapping(value = "/creditAmountInfoV2", method = RequestMethod.GET)
    public CreditAmountInfoVoV2 getCreditAmountInfoV2() {
        return creditAmountInfoService.getCreditAmountInfoV2(ParameterThreadLocal.getUid());
    }

    /**
     * 获取用户账户额度
     *
     * @return
     */
    @RequestMapping(value = "/rpc/getAccountLimit", method = RequestMethod.GET)
    public AccountResp getAccountLimit(String uid, String businessType) {
        return accountService.getAccountLimit(uid, businessType);
    }

    /**
     * 还享借主页
     *
     * @return
     */
    @RequestMapping(value = "/enjoyLendHome", method = RequestMethod.GET)
    public EnjoyLendHome getEnjoyLendHome() {
        return enjoyLendHomeService.getEnjoyLendHome();
    }


}
