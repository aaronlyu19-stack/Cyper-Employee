package cn.caijiajia.loancore.loancorebatch.processor.daily.file.listener;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.loancorebatch.DefaultBatchSkipListener;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 还款文件异常处理监听器
 *
 * @author wangzhicheng
 **/
@Slf4j
@Component
public class RepayFileSkipListener extends DefaultBatchSkipListener<RepayFileContext, RepayFileContext> {

    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    @Override
    public String geyBizKey(ProcessData<RepayFileContext, RepayFileContext> processData, Throwable t) {
        return processData.getReadData().getUid();
    }

    @Override
    protected void handleBusinessException(ProcessData<RepayFileContext, RepayFileContext> processData, Throwable t) {
        Map<String, LoanRepayFileDO> repayFileDOMap = processData.getReadData().getRepayFileDOMap();
        log.error(String.format("uid：%s 还款文件入账异常", processData.getReadData().getUid()), t);
        Set<String> billNos = processData.getReadData().getRepayDetailMap().values().stream()
                .flatMap(repayDetailDOS -> repayDetailDOS.stream().map(LoanRepayDetailDO::getBillNo))
                .collect(Collectors.toSet());
        String errMsg = StringUtils.left(t.getMessage(), 128);
        loanFileIncomeRepositoryProxy.saveRepayFileAndLoanFile(
                new ArrayList<>(repayFileDOMap.values()),
                FileTaskStatusEnum.FAIL.name(),
                errMsg,
                billNos
        );
    }

}
