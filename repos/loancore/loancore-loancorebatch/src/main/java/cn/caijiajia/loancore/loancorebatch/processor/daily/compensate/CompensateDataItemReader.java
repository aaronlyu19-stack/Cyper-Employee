package cn.caijiajia.loancore.loancorebatch.processor.daily.compensate;

import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.loancorebatch.context.CompensateContext;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.ext.processor.reader.file.AbstractBatchJobDataItemFileReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * 日切数据读取
 *
 * @author zfl
 * @date 2024/10/29 11:33
 */
public class CompensateDataItemReader extends AbstractBatchJobDataItemFileReader<CompensateContext, CompensateContext> {

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Autowired
    private LoanInfoService loanInfoService;


    public CompensateDataItemReader(Integer theadNum, Integer podNum) {
        super(theadNum, podNum);
    }


    @Override
    protected CompensateContext transform(String key, BatchJobData jobData) {
        CompensateContext context = new CompensateContext();
        // ~ 添加业务日期
        String[] split = key.split(StringPool.COMMA);
        ExceptionUtils.checkArgument(split.length == 2, "获取数据key失败");
        String uid = split[1];
        String billNo = split[0];
        if (BatchGlobalContext.getBizDate() == null) {
            SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
            BatchGlobalContext.setBizDate(systemStatusDO.getBusinessDate());
        }
        context.setUid(uid);
        context.setBillNo(billNo);
        loanInfoService.loadCompensateContext(uid, billNo, context);
        return context;
    }


}