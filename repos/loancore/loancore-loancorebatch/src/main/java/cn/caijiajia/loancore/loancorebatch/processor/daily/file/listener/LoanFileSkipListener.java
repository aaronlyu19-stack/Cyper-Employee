package cn.caijiajia.loancore.loancorebatch.processor.daily.file.listener;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.ILoanFileDao;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.DefaultBatchSkipListener;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 账务文件异常处理监听器
 *
 * @author wangzhicheng
 **/
@Slf4j
@Component
public class LoanFileSkipListener extends DefaultBatchSkipListener<LoanFileContext, LoanFileContext> {

    @Autowired
    private DaoFactory daoFactory;

    @Override
    public String geyBizKey(ProcessData<LoanFileContext, LoanFileContext> processData, Throwable t) {
        return processData.getReadData().getLoanFileDO().getBillNo();
    }

    @Override
    protected void handleBusinessException(ProcessData<LoanFileContext, LoanFileContext> processData, Throwable t) {
        log.error(String.format("订单：%s 账务文件入账异常", processData.getReadData().getLoanFileDO().getBillNo()), t);

        Long id = processData.getReadData().getLoanFileDO().getId();
        String uid = processData.getReadData().getLoanFileDO().getUid();
        String errMsg = StringUtils.left(t.getMessage(), 128);
        daoFactory.getDao(ILoanFileDao.class)
                .updateStatusAndMsg(
                        id,
                        uid,
                        FileTaskStatusEnum.FAIL.name(),
                        errMsg
        );
    }


}
