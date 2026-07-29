package cn.caijiajia.loancore.loancorebatch.processor.daily.file.process;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.TermFileTag;
import cn.caijiajia.loancore.dal.dao.ILoanLendFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 放款文件入账处理
 *
 */
public class LendFileDataProcess extends AbstractBatchJobDataItemProcess<LendFileContext, LendFileContext> {

    @Autowired
    @Setter
    private DaoFactory daoFactory;

    @Autowired
    @Setter
    private AccountRepositoryProxy accountRepositoryProxy;

    @Override
    protected LendFileContext doProcess(LendFileContext lendFileContext) {
        String id = lendFileContext.getId();
        String uid = lendFileContext.getUid();

        // 加载放款文件数据
        LoanLendFileDO lendFileDO = daoFactory
                .getDao(ILoanLendFileDao.class)
                .findById(
                        Long.valueOf(id),
                        uid
                );
        lendFileContext.setLendFileDO(lendFileDO);

        // 加载账务分期数据
        List<LoanTermFileDO> loanTermFileDOList = findLoanTermFiles(lendFileDO);
        lendFileContext.setLoanTermFileDOList(loanTermFileDOList);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanTermFileDOList), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "放款分期文件数据缺失");

        // 加载客户号
        String customerNo = accountRepositoryProxy.queryCustomerNoByUid(uid);
        lendFileContext.setCustomerNo(customerNo);
        ExceptionUtils.checkArgumentWithExtraMsg(StringUtils.isNoneBlank(customerNo), ErrorResponseEnum.ACCOUNT_CUSTOMER_NOT_EXIST, customerNo);

        return lendFileContext;
    }

    /**
     * 查询放款分期文件数据
     *
     * 支持多还款计划场景:需要同步原始还款计划和最新还款计划数据
     * 数据优先级:优先获取标记为 LEND_SNAPSHOT 的放款快照数据
     * 降级策略:若无快照数据,则获取 file_tag 为空的数据(即未标记的原始数据)
     *
     * @param lendFileDO 放款文件信息,包含批次号、账单号、用户ID等查询条件
     * @return 符合条件的账务分期文件列表
     */
    private List<LoanTermFileDO> findLoanTermFiles(LoanLendFileDO lendFileDO) {
        // 根据批次号、账单号、用户ID查询所有分期文件
        List<LoanTermFileDO> loanTermFileDOList = daoFactory
                .getDao(ILoanTermFileDao.class)
                .findAllByCondition(
                        lendFileDO.getBatchNo(),
                        lendFileDO.getBillNo(),
                        lendFileDO.getUid()
                );
        if (CollectionUtils.isEmpty(loanTermFileDOList)){
            return loanTermFileDOList;
        }

        // 优先取 file_tag = 'LEND_SNAPSHOT' 的数据
        List<LoanTermFileDO> snapshotList = loanTermFileDOList.stream()
                .filter(item -> TermFileTag.LEND_SNAPSHOT.name().equals(item.getFileTag()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(snapshotList)) {
            return snapshotList;
        }

        // 否则取 file_tag 为空的数据
        return loanTermFileDOList.stream()
                .filter(item -> StringUtils.isBlank(item.getFileTag()))
                .collect(Collectors.toList());
    }
}
