package cn.sunline.cls.own.batch.dataInit.impl;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.query.AccountInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.infrastructure.server.repos.RAccount;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zfl
 * @date 2023/6/5 10:12
 */
@Component
public class AccountDataInitService implements DataInitInterface {
    @Autowired
    private AccountInquirer accountInquirer;
    @Autowired
    private RAccount rAccount;
    @Autowired(required = false)
    private DistributedLock distributedLock;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private AccountService accountService;
    @Autowired
    private LoanInquirer loanInquirer;

    public Logger logger = LoggerFactory.getLogger(getClass());
    private static final String LOCK_KEY_PREFIX = "loancore:createAccount:";

    @Override
    public void initData(Map<String, String> fileDatum) {
        Account account = JSON.parseObject(JSON.toJSONString(fileDatum), Account.class);
        String lockKey = LOCK_KEY_PREFIX.concat(account.getUid()).concat(account.getBusinessType());
        try {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
            //查询账户是否存在
            Account existAccount = accountInquirer.findContrByUid(account.getUid(), account.getBusinessType(), account.getChannel());
            if (Objects.nonNull(existAccount)){
                if (loanCoreAppConfig.getDataInitConfig().isUpdateDueStatus()){
                    //更新逾期状态
                    updateAccountOverDueStatus(account.getUid(), account.getBusinessType());
                }else {
                    //更新最大逾期状态
                    existAccount.setHstMaxOverdueStage(account.getHstMaxOverdueStage());
                    rAccount.save(existAccount);
                }
                return;
            }
            //账户不存在则新增
            rAccount.save(account);
        }catch (Exception ex){
            logger.warn("accountInitData error uid:{}", account.getUid() ,ex);
        }finally {
            LockUtils.releaseDistributedLock(distributedLock, lockKey);
        }
    }

    @Override
    public String getDealWithImpl() {
        return "accountDataInitService";
    }

    private void updateAccountOverDueStatus(String uid, String businessType){
        if (StringUtils.isAnyBlank(uid, businessType)){
            return;
        }
        List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
        if (ShuHeCommonConstans.BUSINESS_TYPE_API_ASSET.equals(businessType)){
            accountService.updateApiAccountOverDueStatus(uid, clsLoans, false);
        }
        accountService.updateAccountOverDueStatus(uid, Collections.singletonList(businessType), clsLoans, false);
    }
}
