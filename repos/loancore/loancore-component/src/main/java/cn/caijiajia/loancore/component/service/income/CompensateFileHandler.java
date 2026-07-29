package cn.caijiajia.loancore.component.service.income;

import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.common.type.RechargeFileTypeEnum;
import cn.caijiajia.loancore.dal.dao.ILoanCompensateDetailFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateDetailFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 代偿文件回灌
 * @description: CompensateFileHandler
 * @author: zfl
 * @create: 2025-10-22 11:44
 **/
@Slf4j
@Service
public class CompensateFileHandler extends AbstractFileIncomeHandler{

    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    private static final String INCOME_FIELDS = "batchNo,bizKey,uid,billNo,compensateType,termNo,compensateDate,compensateAmount,compensatePrin,compensateInt,compensateGuarFee,compensatePen";

    @Override
    public String fileType() {
        return RechargeFileTypeEnum.COMPENSATE.name();
    }

    @Override
    public void saveFileDetails(List<String> lines) {
        try {
            List<LoanCompensateFileDO> loanCompensateFileDOS = ClsCollectionUtil.convertEntryList(
                    lines,
                    INCOME_FIELDS,
                    CommonSymbolConstant.COMMA,
                    LoanCompensateFileDO.class
            );
            loanCompensateFileDOS.forEach(this::initializeRepayFileBO);
            List<LoanCompensateDetailFileDO> loanCompensateDetailFileDOS = ClsCollectionUtil.convertEntryList(
                    lines,
                    INCOME_FIELDS,
                    CommonSymbolConstant.COMMA,
                    LoanCompensateDetailFileDO.class
            );
            loanFileIncomeRepositoryProxy.batchSaveCompensateFileDetails(loanCompensateFileDOS, loanCompensateDetailFileDOS);
        } catch (Exception ex) {
            log.error("代偿文件保存失败", ex);
            ExceptionUtils.failWithExtraMsg(ErrorResponseEnum.FILE_DETAIL_SAVE_ERROR, "代偿");
        }
    }

    @Override
    public Long countByCondition(String batchNo) {
        return daoFactory.getDao(ILoanCompensateDetailFileDao.class).countByCondition(batchNo);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo, Integer deleteBatchSize) {
        loanFileIncomeRepositoryProxy.deleteCompensateFileDetails(batchNo, deleteBatchSize);
    }

    private void initializeRepayFileBO(LoanCompensateFileDO loanCompensateFileDO) {
        loanCompensateFileDO.setHandleStatus(FileTaskStatusEnum.INIT.name());
    }
}
