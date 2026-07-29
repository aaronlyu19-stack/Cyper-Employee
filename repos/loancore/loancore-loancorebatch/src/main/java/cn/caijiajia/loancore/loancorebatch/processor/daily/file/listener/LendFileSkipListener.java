package cn.caijiajia.loancore.loancorebatch.processor.daily.file.listener;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.loancorebatch.DefaultBatchSkipListener;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 放款文件异常处理监听器
 *
 * @author wangzhicheng
 **/
@Slf4j
@Component
public class LendFileSkipListener extends DefaultBatchSkipListener<LendFileContext, LendFileContext> {

    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    @Override
    public String geyBizKey(ProcessData<LendFileContext, LendFileContext> processData, Throwable t) {
        return processData.getReadData().getLendFileDO().getBillNo();
    }

    @Override
    protected void handleBusinessException(ProcessData<LendFileContext, LendFileContext> processData, Throwable t) {
        LoanLendFileDO lendFileDO = processData.getReadData().getLendFileDO();
        log.error(String.format("订单：%s 放款文件入账异常", lendFileDO.getBillNo()), t);

        String errMsg = StringUtils.left(t.getMessage(), 128);
        loanFileIncomeRepositoryProxy.saveLendFileAndLoanFile(
                Collections.singletonList(lendFileDO),
                FileTaskStatusEnum.FAIL.name(),
                errMsg
        );
    }


}
