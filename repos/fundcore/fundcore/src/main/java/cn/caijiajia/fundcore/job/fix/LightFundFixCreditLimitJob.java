package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoExample;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.CreditInfoMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 外部参数：资方名称,查询数量
 * Created by huangshimin on 2021-02-22.
 */
@JobInfo
public class LightFundFixCreditLimitJob extends FundcoreJobExecutor {

    @Autowired
    private CreditInfoMapper creditInfoMapper;
    @Autowired
    private AccountLimitQueryService accountLimitQueryService;


    @Override
    protected void executeInternal(String limit) {
        List<CreditInfo> creditInfos = queryCreditInfoList(Integer.valueOf(limit));
        creditInfos.forEach(info -> accountLimitQueryService.getAccountInfo(info));
    }

    private List<CreditInfo> queryCreditInfoList(Integer limit) {
        CreditInfoExample example = new CreditInfoExample();
        example.createCriteria().andCreditAvailableLimitLessThan(0)
                .andChannelEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        example.setOrderByClause("id limit " + limit);
        return creditInfoMapper.selectByExample(example);
    }
}
