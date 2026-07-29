package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday;

import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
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
public class CutDayDataItemReader extends AbstractBatchJobDataItemFileReader<CutDayContext, CutDayContext> {

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;


    public CutDayDataItemReader(Integer theadNum, Integer podNum) {
        super(theadNum, podNum);
    }


    @Override
    protected CutDayContext transform(String key, BatchJobData jobData) {
        String[] split = key.split(StringPool.COMMA);
        ExceptionUtils.checkArgument(split.length == 2, "获取数据key失败");
        String uid = split[1];
        long id = Long.parseLong(split[0]);
        if (BatchGlobalContext.getBizDate() == null) {
            SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
            BatchGlobalContext.setBizDate(systemStatusDO.getBusinessDate());
        }
        CutDayContext context = new CutDayContext();
        context.setId(id);
        context.setUid(uid);
        return context;
    }


}