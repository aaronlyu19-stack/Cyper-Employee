package cn.caijiajia.loancore.loancorebatch.processor.daily.file.process;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ILoanFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.loancorebatch.context.LoanRechargeContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import com.alibaba.fastjson.JSON;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 账务文件处理
 *
 */
public class LoanFileDataProcess extends AbstractBatchJobDataItemProcess<LoanFileContext, LoanFileContext> {

    @Autowired
    @Setter
    private DaoFactory daoFactory;

    @Override
    protected LoanFileContext doProcess(LoanFileContext loanFileContext) {
        String id = loanFileContext.getId();
        String uid = loanFileContext.getUid();

        // 加载账务文件
        LoanFileDO loanFileDO = daoFactory
                .getDao(ILoanFileDao.class)
                .findById(
                        Long.valueOf(id),
                        uid
                );
        loanFileContext.setLoanFileDO(loanFileDO);

        // 加载账务分期数据
        List<LoanTermFileDO> loanTermFileDOList = findLoanTermFiles(uid, loanFileDO);
        loanFileContext.setLoanTermFileDOList(loanTermFileDOList);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanTermFileDOList), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "账务分期文件数据缺失");

        return loanFileContext;
    }

    /**
     * 查询账务分期文件
     *
     * @param uid 用户id
     * @param loanFileDO 账务文件
     * @return 账务分期文件
     */
    private List<LoanTermFileDO> findLoanTermFiles(String uid, LoanFileDO loanFileDO) {
        List<LoanTermFileDO> loanTermFileDOList = daoFactory
                .getDao(ILoanTermFileDao.class)
                .findAllByCondition(
                        loanFileDO.getBatchNo(),
                        loanFileDO.getBillNo(),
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
