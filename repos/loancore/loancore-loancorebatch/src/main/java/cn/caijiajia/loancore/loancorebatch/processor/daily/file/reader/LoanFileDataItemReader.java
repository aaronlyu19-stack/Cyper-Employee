package cn.caijiajia.loancore.loancorebatch.processor.daily.file.reader;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ILoanFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.loancorebatch.context.LoanRechargeContext;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.ext.processor.reader.file.AbstractBatchJobDataItemFileReader;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 账务文件Reader
 */
public class LoanFileDataItemReader extends AbstractBatchJobDataItemFileReader<LoanFileContext, LoanFileContext> {

    /**
     * LoanFileDataItemReader
     *
     * @param theadNum 线程数
     * @param podNum 容器数
     */
    public LoanFileDataItemReader(Integer theadNum, Integer podNum) {
        super(theadNum, podNum);
    }

    @Override
    protected LoanFileContext transform(String key, BatchJobData jobData) {
        String[] split = key.split(StringPool.COMMA);
        ExceptionUtils.checkArgument(split.length == 2, "账务文件获取数据key失败");

        String id = split[0];
        String uid = split[1];
        LoanFileContext context = new LoanFileContext();
        context.setId(id);
        context.setUid(uid);
        return context;
    }

}