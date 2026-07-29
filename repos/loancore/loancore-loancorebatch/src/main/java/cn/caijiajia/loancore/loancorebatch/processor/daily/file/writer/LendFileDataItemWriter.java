package cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.common.type.RechargeFileTypeEnum;
import cn.caijiajia.loancore.dal.dao.ILoanFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanLendFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanRechargeTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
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
 * 放款文件写入
 *
 */
@Slf4j
@Component
public class LendFileDataItemWriter extends AbstractBatchJobDataItemWriter<LendFileContext, LendFileContext> {

    @Autowired
    @Setter
    private FileDataService fileDataService;
    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    @Setter
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    @Override
    protected void doWrite(List<? extends LendFileContext> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        if (log.isDebugEnabled()){
            log.debug("LendFileDataItemWriter write:{}, count:{}", JSON.toJSONString(list), list.size());
        }
        // 资金账、客户账入账
        list.forEach(fileDataService::lend);
        // 更新放款、账务文件状态
        saveLoanLendFiles(list);
    }

    private void saveLoanLendFiles(List<? extends LendFileContext> list) {
        List<LoanLendFileDO> loanLendFileDOList = list
                .stream()
                .map(LendFileContext::getLendFileDO)
                .collect(Collectors.toList());
        loanFileIncomeRepositoryProxy.saveLendFileAndLoanFile(loanLendFileDOList, FileTaskStatusEnum.SUCCESS.name(), null);
    }

}
