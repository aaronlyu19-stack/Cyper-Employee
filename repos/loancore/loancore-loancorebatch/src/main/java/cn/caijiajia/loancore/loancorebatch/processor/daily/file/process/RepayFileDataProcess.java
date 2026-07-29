package cn.caijiajia.loancore.loancorebatch.processor.daily.file.process;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ILoanRepayDetailFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanRepayFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import com.google.common.collect.Lists;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款文件处理
 *
 */
public class RepayFileDataProcess extends AbstractBatchJobDataItemProcess<RepayFileContext, RepayFileContext> {

    @Autowired
    @Setter
    private DaoFactory daoFactory;

    @Override
    protected RepayFileContext doProcess(RepayFileContext repayFileContext) {
        String uid = repayFileContext.getUid();
        String batchNo = repayFileContext.getBatchNo();

        // 还款文件
        List<LoanRepayFileDO> loanRepayFileDOS = daoFactory.getDao(ILoanRepayFileDao.class)
                .findAllByUid(batchNo, uid);
        Map<String, LoanRepayFileDO> repayFileDOMap = loanRepayFileDOS
                .stream()
                .collect(Collectors.toMap(LoanRepayFileDO::getRepaySerialNo, Function.identity()));
        repayFileContext.setRepayFileDOMap(repayFileDOMap);

        // 还款明细
        List<LoanRepayDetailDO> repayDetailDOList = daoFactory.getDao(ILoanRepayDetailFileDao.class)
                .findAllByCondition(
                        batchNo,
                        new ArrayList<>(repayFileDOMap.keySet()),
                        uid
                );
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(repayDetailDOList), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "还款明细数据缺失");
        Map<String, List<LoanRepayDetailDO>> repayDetailMap = repayDetailDOList.stream().collect(Collectors.groupingBy(LoanRepayDetailDO::getRepaySerialNo));
        ExceptionUtils.checkArgument(repayDetailMap.size() == repayFileDOMap.size(), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "还款明细数据缺失");
        repayFileContext.setRepayDetailMap(repayDetailMap);
        Set<String> billNos = repayDetailDOList.stream().map(LoanRepayDetailDO::getBillNo).collect(Collectors.toSet());
        // 加载账务分期数据
        List<LoanTermFileDO> loanTermFileDOList = findLoanTermFiles(uid, batchNo, billNos);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanTermFileDOList), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "还款分期数据缺失");
        Map<String, List<LoanTermFileDO>> termFileDoMap = loanTermFileDOList
                .stream()
                .collect(Collectors.groupingBy(LoanTermFileDO::getBillNo));
        ExceptionUtils.checkArgument(termFileDoMap.size() == billNos.size(), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "还款分期数据缺失");
        repayFileContext.setTermFileDoMap(termFileDoMap);

        return repayFileContext;
    }

    /**
     * 查询账务分期文件
     *
     * @param uid 用户id
     * @param batchNo 批次号
     * @param billNos 账单号
     * @return 账务分期文件
     */
    private List<LoanTermFileDO> findLoanTermFiles(String uid, String batchNo, Set<String> billNos) {
        List<LoanTermFileDO> loanTermFileDOList = daoFactory
                .getDao(ILoanTermFileDao.class)
                .findAllByCondition(
                        batchNo,
                        Lists.newArrayList(billNos),
                        uid
                );
        if (CollectionUtils.isNotEmpty(loanTermFileDOList)){
            loanTermFileDOList = loanTermFileDOList
                    .stream()
                    .filter(termfile -> StringUtils.isBlank(termfile.getFileTag()))
                    .collect(Collectors.toList());
        }
        return loanTermFileDOList;
    }
}
