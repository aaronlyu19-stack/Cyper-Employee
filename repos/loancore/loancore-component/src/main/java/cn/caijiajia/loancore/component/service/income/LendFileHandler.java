package cn.caijiajia.loancore.component.service.income;

import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.common.type.RechargeFileTypeEnum;
import cn.caijiajia.loancore.dal.dao.ILoanLendFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.StreamUtil;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 借款文件处理
 *
 * @author wangzhicheng
 **/
@Slf4j
@Service
public class LendFileHandler extends AbstractFileIncomeHandler{

    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    private static final String INCOME_FIELDS = "batchNo,billNo,uid,exBizOrderId,outOrderNo,fundOrderNo,lendDate,withdrawDate,loanPrincipal,loanTerm,lendPurpose,productCd,riskIntRate,bank,assetId,channel";

    @Override
    public String fileType() {
        return RechargeFileTypeEnum.LEND.name();
    }

    @Override
    public void saveFileDetails(List<String> lines) {
        try {
            List<LoanLendFileDO> lendFiles = ClsCollectionUtil.convertEntryList(
                    lines,
                    INCOME_FIELDS,
                    CommonSymbolConstant.COMMA,
                    LoanLendFileDO.class
            );
            lendFiles.forEach(this::initializeLendFileBO);
            loanFileIncomeRepositoryProxy.batchSaveLendFileDetails(lendFiles);
        } catch (Exception ex) {
            log.error("放款文件数据保存失败", ex);
            ExceptionUtils.failWithExtraMsg(ErrorResponseEnum.FILE_DETAIL_SAVE_ERROR, "放款");
        }
    }

    @Override
    public Long countByCondition(String batchNo) {
        return daoFactory.getDao(ILoanLendFileDao.class).countByCondition(batchNo);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo, Integer deleteBatchSize) {
        loanFileIncomeRepositoryProxy.deleteLendFileDetails(batchNo, deleteBatchSize);
    }

    private void initializeLendFileBO(LoanLendFileDO loanLendFileDO) {
        loanLendFileDO.setHandleStatus(FileTaskStatusEnum.INIT.name());
    }
}
