package cn.caijiajia.loancore.loancorebatch.processor.daily.buyback;

import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.loancorebatch.context.BuybackContext;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.ext.processor.reader.file.AbstractBatchJobDataItemFileReader;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 回购数据读取
 *
 * @author zfl
 * @date 2024/10/29 11:33
 */
public class BuybackDataItemReader extends AbstractBatchJobDataItemFileReader<BuybackContext, BuybackContext> {

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;


    /**
     * 回购数据读取
     * @param theadNum  线程数
     * @param podNum    pod数
     */
    public BuybackDataItemReader(Integer theadNum, Integer podNum) {
        super(theadNum, podNum);
    }


    @Override
    protected BuybackContext transform(String key, BatchJobData jobData) {
        BuybackContext context = new BuybackContext();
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
        return context;
    }


}