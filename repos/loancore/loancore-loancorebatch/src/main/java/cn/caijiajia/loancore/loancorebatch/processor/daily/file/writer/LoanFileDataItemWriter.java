package cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.ILoanFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.loancorebatch.context.LoanRechargeContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemWriter;
import com.alibaba.fastjson.JSON;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 账务文件写入
 */
@Slf4j
@Component
public class LoanFileDataItemWriter extends AbstractBatchJobDataItemWriter<LoanFileContext, LoanFileContext> {

    @Autowired
    @Setter
    private FileDataService fileDataService;
    @Autowired
    @Setter
    private DaoFactory daoFactory;

    @Override
    protected void doWrite(List<? extends LoanFileContext> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        if (log.isDebugEnabled()){
            log.debug("LoanFileDataItemWriter write:{}, count:{}", JSON.toJSONString(list), list.size());
        }
        // 同步分期
        list.forEach(loanFileContext -> fileDataService.syncTerm(loanFileContext));
        // 更新账务文件状态
        saveLoanFiles(list);
    }

    private void saveLoanFiles(List<? extends LoanFileContext> list) {
        List<LoanFileDO> loanFileDOS = list.stream()
                .map(LoanFileContext::getLoanFileDO)
                .collect(Collectors.toList());
        loanFileDOS.forEach(loanFileDO ->
                loanFileDO.setHandleStatus(FileTaskStatusEnum.SUCCESS.name()));
        daoFactory.getDao(ILoanFileDao.class).saveAll(loanFileDOS);
    }
}
