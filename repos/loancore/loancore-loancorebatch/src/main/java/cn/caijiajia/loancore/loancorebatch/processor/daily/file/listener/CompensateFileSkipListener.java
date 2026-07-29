package cn.caijiajia.loancore.loancorebatch.processor.daily.file.listener;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateFileDO;
import cn.caijiajia.loancore.loancorebatch.DefaultBatchSkipListener;
import cn.caijiajia.loancore.loancorebatch.context.CompensateFileContext;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 代偿文件丢弃处理
 * @description: CompensateFileSkipListener
 * @author: zfl
 * @create: 2025-09-07 15:10
 **/

@Slf4j
@Component
public class CompensateFileSkipListener extends DefaultBatchSkipListener<CompensateFileContext, CompensateFileContext> {

    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    @Override
    public String geyBizKey(ProcessData<CompensateFileContext, CompensateFileContext> processData, Throwable t) {
        return processData.getReadData().getLoanCompensateFileDO().getBizKey();
    }

    @Override
    protected void handleBusinessException(ProcessData<CompensateFileContext, CompensateFileContext> processData, Throwable t) {
        LoanCompensateFileDO compensateFileDO = processData.getReadData().getLoanCompensateFileDO();
        log.error(String.format("代偿流水：%s 代偿文件入账异常", compensateFileDO.getBizKey()), t);
        String errMsg = StringUtils.left(t.getMessage(), 128);
        loanFileIncomeRepositoryProxy.saveCompensateFile(
                Collections.singletonList(compensateFileDO),
                FileTaskStatusEnum.FAIL.name(),
                errMsg
        );
    }

}
