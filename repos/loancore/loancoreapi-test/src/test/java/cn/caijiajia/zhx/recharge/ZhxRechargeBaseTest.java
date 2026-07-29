package cn.caijiajia.zhx.recharge;

import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.zhx.ZhxShardingBaseTest;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: ZhxRechgargeBaseTest
 * @author: zfl
 * @create: 2025-08-24 11:57
 **/

public class ZhxRechargeBaseTest extends ZhxShardingBaseTest {

    @Autowired
    private DaoFactory daoFactory;

    @Override
    protected void mock() {

    }


    /**
     * 账务文件初始化
     *
     * @param billNos billNos
     */
    protected List<LoanFileDO> initLoanFile(List<String> billNos) {
        List<LoanFileDO> loanFileDos = DataFileUtil.readFileList("recharge/loanFile.json", LoanFileDO.class);
        List<LoanFileDO> filterDos = loanFileDos.stream()
                .filter(loanFileDO -> billNos.contains(loanFileDO.getBillNo()))
                .collect(Collectors.toList());
        Set<String> batchNos = filterDos.stream().map(LoanFileDO::getBatchNo).collect(Collectors.toSet());
        ILoanFileDao loanFileDao = daoFactory.getDao(ILoanFileDao.class);
        batchNos.forEach(loanFileDao::deleteAllByBatchNo);
        loanFileDao.saveAll(filterDos);
        return filterDos;
    }

    /**
     * 放款文件初始化
     *
     * @param billNos billNos
     */
    protected List<LoanLendFileDO> initLoanLendFile(List<String> billNos) {
        List<LoanLendFileDO> loanLendFileDOS = DataFileUtil.readFileList("recharge/loanLendFile.json", LoanLendFileDO.class);
        List<LoanLendFileDO> filterDos = loanLendFileDOS.stream()
                .filter(loanFileDO -> billNos.contains(loanFileDO.getBillNo()))
                .collect(Collectors.toList());
        Set<String> batchNos = filterDos.stream().map(LoanLendFileDO::getBatchNo).collect(Collectors.toSet());
        ILoanLendFileDao dao = daoFactory.getDao(ILoanLendFileDao.class);
        batchNos.forEach(dao::deleteAllByBatchNo);
        dao.saveAll(filterDos);
        return filterDos;
    }

    /**
     * 还款计划初始化
     *
     * @param billNos billNos
     */
    protected List<LoanTermFileDO> initLoanTermFile(List<String> billNos) {
        List<LoanTermFileDO> loanTermFileDOS = DataFileUtil.readFileList("recharge/loanTermFile.json", LoanTermFileDO.class);
        List<LoanTermFileDO> filterDos = loanTermFileDOS.stream()
                .filter(loanFileDO -> billNos.contains(loanFileDO.getBillNo()))
                .collect(Collectors.toList());
        Set<String> batchNos = filterDos.stream().map(LoanTermFileDO::getBatchNo).collect(Collectors.toSet());
        ILoanTermFileDao dao = daoFactory.getDao(ILoanTermFileDao.class);
        batchNos.forEach(dao::deleteAllByBatchNo);
        dao.saveAll(filterDos);
        return filterDos;
    }

    /**
     * 还款文件初始化
     *
     * @param repaySerialNo repaySerialNo
     */
    protected List<LoanRepayFileDO> initLoanRepayFile(List<String> repaySerialNos) {
        List<LoanRepayFileDO> loanRepayFileDOS = DataFileUtil.readFileList("recharge/loanRepayFile.json", LoanRepayFileDO.class);
        List<LoanRepayFileDO> filterDos = loanRepayFileDOS.stream()
                .filter(loanFileDO -> repaySerialNos.contains(loanFileDO.getRepaySerialNo()))
                .collect(Collectors.toList());
        Set<String> batchNos = filterDos.stream().map(LoanRepayFileDO::getBatchNo).collect(Collectors.toSet());
        ILoanRepayFileDao dao = daoFactory.getDao(ILoanRepayFileDao.class);
        batchNos.forEach(dao::deleteAllByBatchNo);
        dao.saveAll(filterDos);
        return filterDos;
    }

    /**
     * 批量回灌文件初始化
     *
     * @param bizKey bizKey
     * @return List<LoanCompensateFileDO>
     */
    protected LoanCompensateFileDO initLoanCompensateFile(String bizKey) {
        List<LoanCompensateFileDO> loanCompensateFileDOS = DataFileUtil.readFileList("recharge/compensateFile.json", LoanCompensateFileDO.class);
        List<LoanCompensateFileDO> filterDos = loanCompensateFileDOS.stream()
                .filter(loanFileDO -> bizKey.equals(loanFileDO.getBizKey()))
                .collect(Collectors.toList());
        Set<String> batchNos = filterDos.stream().map(LoanCompensateFileDO::getBatchNo).collect(Collectors.toSet());
        ILoanCompensateFileDao dao = daoFactory.getDao(ILoanCompensateFileDao.class);
        batchNos.forEach(dao::deleteAllByBatchNo);
        dao.saveAll(filterDos);
        return filterDos.get(0);
    }

    /**
     * 还款文件初始化
     *
     * @param repaySerialNo repaySerialNo
     */
    protected List<LoanRepayDetailDO> initLoanRepayDetailFile(List<String> repaySerialNos) {
        List<LoanRepayDetailDO> loanRepayFileDOS = DataFileUtil.readFileList("recharge/loanRepayDetailFile.json", LoanRepayDetailDO.class);
        List<LoanRepayDetailDO> filterDos = loanRepayFileDOS.stream()
                .filter(loanFileDO -> repaySerialNos.contains(loanFileDO.getRepaySerialNo()))
                .collect(Collectors.toList());
        Set<String> batchNos = filterDos.stream().map(LoanRepayDetailDO::getBatchNo).collect(Collectors.toSet());
        ILoanRepayDetailFileDao dao = daoFactory.getDao(ILoanRepayDetailFileDao.class);
        batchNos.forEach(dao::deleteAllByBatchNo);
        dao.saveAll(filterDos);
        return filterDos;
    }

    /**
     * 批量回灌文件初始化
     *
     * @param bizKey bizKey
     * @return List<LoanCompensateDetailFileDO>
     */
    protected List<LoanCompensateDetailFileDO> initLoanCompensateDetailFile(String bizKey) {
        List<LoanCompensateDetailFileDO> loanRepayFileDOS = DataFileUtil.readFileList("recharge/compensateDetailFile.json", LoanCompensateDetailFileDO.class);
        List<LoanCompensateDetailFileDO> filterDos = loanRepayFileDOS.stream()
                .filter(loanFileDO -> bizKey.equals(loanFileDO.getBizKey()))
                .collect(Collectors.toList());
        Set<String> batchNos = filterDos.stream().map(LoanCompensateDetailFileDO::getBatchNo).collect(Collectors.toSet());
        ILoanCompensateDetailFileDao dao = daoFactory.getDao(ILoanCompensateDetailFileDao.class);
        batchNos.forEach(dao::deleteAllByBatchNo);
        dao.saveAll(filterDos);
        return filterDos;
    }

    /**
     * 回灌任务初始化
     *
     * @param batchNo batchNo
     */
    protected List<LoanRechargeTaskDO> initLoanRechargeTaskDOs(List<String> batchNo) {
        List<LoanRechargeTaskDO> loanRechargeTaskDOS = DataFileUtil.readFileList("recharge/rechargeTask.json", LoanRechargeTaskDO.class);
        List<LoanRechargeTaskDO> filterDos = loanRechargeTaskDOS.stream()
                .filter(loanFileDO -> batchNo.contains(loanFileDO.getBatchNo()))
                .collect(Collectors.toList());
        Set<String> batchNos = filterDos.stream().map(LoanRechargeTaskDO::getBatchNo).collect(Collectors.toSet());
        ILoanRechargeTaskDao dao = daoFactory.getDao(ILoanRechargeTaskDao.class);
        batchNos.forEach(dao::deleteAllByBatchNo);
        dao.saveAll(filterDos);
        return filterDos;
    }

    /**
     * 打包还款测试-单扣款-多订单
     */
    public LoanLendFileDO packageCompensateInitAndMock(String bizKey) {
        // 初始化代偿文件
        LoanCompensateFileDO loanCompensateFileDO = initLoanCompensateFile(bizKey);
        // 初始化代偿明细
        List<LoanCompensateDetailFileDO> loanCompensateDetailFileDOS = initLoanCompensateDetailFile(bizKey);
        String billNo = loanCompensateFileDO.getBillNo();
        final String repaySerialNo = "MYJQ2025082111001001603128365689495A";
        // 初始化还款文件
        List<LoanRepayFileDO> loanRepayFileDOS = initLoanRepayFile(Lists.newArrayList(repaySerialNo));
        // 初始化还款明细
        List<LoanRepayDetailDO> loanRepayDetailDOS = initLoanRepayDetailFile(Lists.newArrayList(repaySerialNo));
        List<String> billNos = loanRepayDetailDOS.stream()
                .map(LoanRepayDetailDO::getBillNo).collect(Collectors.toList());
        String uid = loanCompensateFileDO.getUid();
        // 初始化放款文件
        List<LoanLendFileDO> loanLendFileDOS = initLoanLendFile(billNos);
        // 初始化账务文件
        List<LoanFileDO> loanFileDOS = initLoanFile(billNos);
        // 初始化还款计划文件
        List<LoanTermFileDO> loanTermFileDOS = initLoanTermFile(billNos);
        LoanLendFileDO loanLendFileDO = loanLendFileDOS.get(0);
        Set<String> batchNos = loanTermFileDOS.stream()
                .map(LoanTermFileDO::getBatchNo).collect(Collectors.toSet());
        // 回灌任务初始化
        initLoanRechargeTaskDOs(Lists.newArrayList(batchNos));
        // 账户初始化
        initAndClean(uid, loanLendFileDO.getAssetId(), loanLendFileDO.getChannel(), loanLendFileDO.getProductCd());
        return loanLendFileDO;
    }

}
