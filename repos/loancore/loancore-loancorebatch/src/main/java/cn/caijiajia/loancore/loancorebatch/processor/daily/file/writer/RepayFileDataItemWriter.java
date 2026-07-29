package cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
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
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 还款文件写入
 */
@Slf4j
@Component
public class RepayFileDataItemWriter extends AbstractBatchJobDataItemWriter<RepayFileContext, RepayFileContext> {

    @Autowired
    @Setter
    private FileDataService fileDataService;
    @Autowired
    @Setter
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    @Override
    protected void doWrite(List<? extends RepayFileContext> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        if (log.isDebugEnabled()){
            log.debug("RepayFileDataItemWriter write:{}, count:{}", JSON.toJSONString(list), list.size());
        }
        // 还款入账
        list.forEach(fileContext -> fileDataService.batchRepay(fileContext));
        // 更新还款文件状态
        saveRepayFiles(list);
    }

    /**
     * 保存还款文件状态
     *
     * @param list 还款文件
     */
    private void saveRepayFiles(List<? extends RepayFileContext> list) {
        List<LoanRepayFileDO> repayFileDOS = list
                .stream()
                .flatMap(repayFileContext -> repayFileContext.getRepayFileDOMap().values().stream())
                .collect(Collectors.toList());
        Set<String> billNoSet = getBillNoSet(list);
        loanFileIncomeRepositoryProxy.saveRepayFileAndLoanFile(
                repayFileDOS,
                FileTaskStatusEnum.SUCCESS.name(),
                null,
                billNoSet
        );
    }

    /**
     * 获取账单号
     *
     * @param list 批次文件
     * @return 账单号
     */
    private Set<String> getBillNoSet(List<? extends RepayFileContext> list) {
        return list.stream()
                .flatMap(l -> l.getRepayDetailMap()
                        .values()
                        .stream()
                        .flatMap(r -> r.stream().map(LoanRepayDetailDO::getBillNo))
                ).collect(Collectors.toSet());
    }
}
