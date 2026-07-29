package cn.caijiajia.loancore.component.service.income;

import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.common.type.RechargeFileTypeEnum;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.MapUtil;
import cn.caijiajia.loancore.function.util.StreamUtil;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 还款计划文件处理
 *
 * @author wangzhicheng
 **/
@Slf4j
@Service
public class LoanFileHandler extends AbstractFileIncomeHandler{

    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    private static final String INCOME_FIELDS = "batchNo,billNo,uid,termNo,pmtDueDate,schdTotalPrin,schdTotalInt,schdTotalGuarFee,schdTotalPen,schdTotalPreFee,fileTag";

    @Override
    public String fileType() {
        return RechargeFileTypeEnum.TERM_PLAN.name();
    }

    @Override
    public void saveFileDetails(List<String> lines) {
        try {
            List<LoanFileDO> loanFileDOList = ClsCollectionUtil.convertEntryList(
                    lines,
                    INCOME_FIELDS,
                    CommonSymbolConstant.COMMA,
                    LoanFileDO.class
            );
            loanFileDOList.forEach(this::initializeLoanFileBO);
            List<LoanTermFileDO> loanTermFileDOList = ClsCollectionUtil.convertEntryList(
                    lines,
                    INCOME_FIELDS,
                    CommonSymbolConstant.COMMA,
                    LoanTermFileDO.class
            );
            loanFileIncomeRepositoryProxy.batchLoanFileDetails(loanFileDOList, loanTermFileDOList);
        } catch (Exception ex) {
            log.error("账务文件保存失败", ex);
            ExceptionUtils.failWithExtraMsg(ErrorResponseEnum.FILE_DETAIL_SAVE_ERROR, "账务");
        }
    }

    @Override
    public Long countByCondition(String batchNo) {
        return daoFactory.getDao(ILoanTermFileDao.class).countByCondition(batchNo);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo, Integer deleteBatchSize) {
        loanFileIncomeRepositoryProxy.deleteTermFileDetails(batchNo, deleteBatchSize);
    }

    private void initializeLoanFileBO(LoanFileDO loanFileDO) {
        loanFileDO.setHandleStatus(FileTaskStatusEnum.INIT.name());
    }
}
