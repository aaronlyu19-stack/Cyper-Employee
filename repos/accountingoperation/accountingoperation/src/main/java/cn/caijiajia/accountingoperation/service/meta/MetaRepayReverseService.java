package cn.caijiajia.accountingoperation.service.meta;

import cn.caijiajia.accountingoperation.common.bo.RepayReverseConfig;
import cn.caijiajia.accountingoperation.common.req.SubmitReverseWorkOrderReq;
import cn.caijiajia.accountingoperation.common.resp.IncomeTradeResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.converter.RepayReverseConverter;
import cn.caijiajia.accountingoperation.datamarket.marketmapper.BcpCommonMapper;
import cn.caijiajia.accountingoperation.delegator.LoanFeignDelegator;
import cn.caijiajia.accountingoperation.domain.MetaRepayReverse;
import cn.caijiajia.accountingoperation.domain.MetaRepayReverseExample;
import cn.caijiajia.accountingoperation.mapper.MetaRepayReverseMapper;
import cn.caijiajia.accountingoperation.service.DelegatorBuildService;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import cn.caijiajia.feignclient.LoanAccountFeignClient;
import cn.caijiajia.loan.common.resp.repayreverse.AccountTradeResp;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class MetaRepayReverseService implements MetaJobUtils.AbstractJobService {

    @Autowired
    private Configs configs;
    @Autowired
    private MetaRepayReverseMapper metaRepayReverseMapper;

    @Autowired
    private RepayReverseConverter repayReverseConverter;
    @Autowired
    private RepayReverseService repayReverseService;
    @Qualifier("transactionManager1")
    private DataSourceTransactionManager transactionManager;
    @Autowired
    private MigrationRepayReverseService migrationRepayReverseService;
    @Autowired
    private BcpCommonMapper bcpCommonMapper;

    @Autowired
    private DelegatorBuildService delegatorBuildService;

    @Autowired
    private LoanFeignDelegator loanFeignDelegator;

    @Autowired
    private LoanAccountFeignClient loanAccountFeignClient;

    @Override
    public void execute(Date date) {
        RepayReverseConfig repayReverseConfig = configs.getRepayReverseConfig();
        Integer batchSize = repayReverseConfig.getBatchSize();
        Date yesterday = DateUtils.addDays(date, -1);
        String day = AbstractMigrationService.dataMarketDateStringFrom(yesterday);
        int count = bcpCommonMapper.countByCriteria(day,
                MigrationRepayReverseService.BCP_CHECK_REPAY_BASE_LOAN);
        if (count == 0) {
            log.info("{}没有内容", day);
            return;
        }
        int alertThreshold = repayReverseConfig.getAlertThreshold();
        if (count > alertThreshold) {
            String content = String.format("日期%s, 当前数量 %d 超过 %d", day, count, alertThreshold);
//            delegatorBuildService.sendEmails(repayReverseConfig.getAlertEmails(), "还款冲销系统发单冲销数过多", content);
            log.warn(content);
            // 手动处理 先 return
            return;
        }
        int pageNum = 1;
        List<MetaRepayReverse> metaRepayReverses;
        do {
            PageHelper.startPage(pageNum, batchSize, false);
            metaRepayReverses = migrationRepayReverseService.selectByDay(day);
//            processMain(insertListAndFilterDup(metaRepayReverses));
            pageNum++;
        } while (metaRepayReverses.size() == batchSize);
    }

    private List<MetaRepayReverse> insertListAndFilterDup(List<MetaRepayReverse> metaRepayReverses) {
        List<MetaRepayReverse> result = Lists.newArrayListWithExpectedSize(metaRepayReverses.size());
        for (MetaRepayReverse reverse : metaRepayReverses) {
            MetaRepayReverseExample example = new MetaRepayReverseExample();
            String uid = reverse.getUid();
            String bizSerial = reverse.getBizSerial();
            example.createCriteria().andUidEqualTo(uid).andBizSerialEqualTo(bizSerial);
            if (metaRepayReverseMapper.countByExample(example) == 0) {
                metaRepayReverseMapper.insertSelective(reverse);
                result.add(reverse);
            } else {
                log.info("重复插入: uid {} bizSerial {}", uid, bizSerial);
            }
        }
        return result;
    }

}
