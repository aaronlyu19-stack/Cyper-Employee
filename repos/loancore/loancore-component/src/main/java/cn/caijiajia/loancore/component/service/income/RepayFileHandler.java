package cn.caijiajia.loancore.component.service.income;

import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.common.type.RechargeFileTypeEnum;
import cn.caijiajia.loancore.dal.dao.ILoanRepayDetailFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.StreamUtil;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 还款文件处理
 *
 * @author wangzhicheng
 **/
@Slf4j
@Service
public class RepayFileHandler extends AbstractFileIncomeHandler{

    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    private static final String INCOME_FIELDS = "batchNo,repaySerialNo,deductType,repayScene,uid,billNo,repayTime,repayAmount,termNo,repayPrin,repayInt,repayGuarFee,repayPen,repayPreFee,compensated";

    @Override
    public String fileType() {
        return RechargeFileTypeEnum.REPAY.name();
    }

    @Override
    public void saveFileDetails(List<String> lines) {
        try {
            List<LoanRepayFileDO> loanRepayFileDOList = ClsCollectionUtil.convertEntryList(
                    lines,
                    INCOME_FIELDS,
                    CommonSymbolConstant.COMMA,
                    LoanRepayFileDO.class
            );
            loanRepayFileDOList.forEach(this::initializeRepayFileBO);
            List<LoanRepayDetailDO> loanRepayDetailDOList = ClsCollectionUtil.convertEntryList(
                    lines,
                    INCOME_FIELDS,
                    CommonSymbolConstant.COMMA,
                    LoanRepayDetailDO.class
            );
            loanFileIncomeRepositoryProxy.batchSaveRepayFileDetails(loanRepayFileDOList, loanRepayDetailDOList);
        } catch (Exception ex) {
            log.error("还款文件保存失败", ex);
            ExceptionUtils.failWithExtraMsg(ErrorResponseEnum.FILE_DETAIL_SAVE_ERROR, "还款");
        }
    }

    @Override
    public Long countByCondition(String batchNo) {
        return daoFactory.getDao(ILoanRepayDetailFileDao.class).countByCondition(batchNo);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo, Integer deleteBatchSize) {
        loanFileIncomeRepositoryProxy.deleteRepayFileDetails(batchNo, deleteBatchSize);
    }

    private void initializeRepayFileBO(LoanRepayFileDO loanRepayFileDO) {
        loanRepayFileDO.setHandleStatus(FileTaskStatusEnum.INIT.name());
    }
}
