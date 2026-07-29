package cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateFileDO;
import cn.caijiajia.loancore.loancorebatch.context.CompensateFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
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
 * CompensateFileDataItemWrite
 * @description: BuyBackFileDataItemWrite
 * @author: zfl
 * @create: 2025-09-04 13:42
 **/
@Slf4j
@Component
public class CompensateFileDataItemWrite extends AbstractBatchJobDataItemWriter<CompensateFileContext, CompensateFileContext> {

    @Autowired
    @Setter
    private FileDataService fileDataService;
    @Autowired
    @Setter
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;
    @Override
    protected void doWrite(List<? extends CompensateFileContext> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        if (log.isDebugEnabled()){
            log.debug("RepayFileDataItemWriter write:{}, count:{}", JSON.toJSONString(list), list.size());
        }
        // 还款入账
            list.forEach(fileContext -> fileDataService.compensate(fileContext));
        // 更新还款文件状态
        saveRepayFiles(list);
    }

    /**
     * 保存还款文件状态
     *
     * @param list 还款文件
     */
    private void saveRepayFiles(List<? extends CompensateFileContext> list) {
        List<LoanCompensateFileDO> compensateFileDOS = list
                .stream()
                .map(CompensateFileContext::getLoanCompensateFileDO)
                .collect(Collectors.toList());
        loanFileIncomeRepositoryProxy.saveCompensateFile(
                compensateFileDOS,
                FileTaskStatusEnum.SUCCESS.name(),
                null
        );
    }
}
