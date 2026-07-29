package cn.caijiajia.loancore.loancorebatch.processor.daily.file.process;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ILoanCompensateDetailFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanCompensateFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateDetailFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.CompensateFileContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 代偿文件数据加载
 * @description: 代偿文件数据加载
 * @author: zfl
 * @create: 2025-09-05 11:05
 **/

public class CompensateFileDataItemProcess extends AbstractBatchJobDataItemProcess<CompensateFileContext, CompensateFileContext> {

    @Autowired
    @Setter
    private DaoFactory daoFactory;

    @Override
    protected CompensateFileContext doProcess(CompensateFileContext compensateFileContext) {
        String id = compensateFileContext.getId();
        String uid = compensateFileContext.getUid();

        // 还款文件
        LoanCompensateFileDO compensateFileDO = daoFactory.getDao(ILoanCompensateFileDao.class)
                .findById(
                        Long.valueOf(id),
                        uid
                );
        compensateFileContext.setLoanCompensateFileDO(compensateFileDO);

        // 还款明细
        List<LoanCompensateDetailFileDO> compensateDetailFileDOS = daoFactory.getDao(ILoanCompensateDetailFileDao.class)
                .findAllByCondition(
                        compensateFileDO.getBatchNo(),
                        compensateFileDO.getBizKey(),
                        uid
                );
        compensateFileContext.setLoanCompensateDetailFileDOS(compensateDetailFileDOS);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(compensateDetailFileDOS), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "代偿明细数据缺失");

        return compensateFileContext;
    }
}
