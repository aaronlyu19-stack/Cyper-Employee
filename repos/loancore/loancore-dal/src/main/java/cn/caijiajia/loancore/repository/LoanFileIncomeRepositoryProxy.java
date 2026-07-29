package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 文件入账相关存储代理
 *
 * @author wangzhicheng
 **/
@Service
public class LoanFileIncomeRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 批量保存回灌文件任务
     *
     * @param loanRechargeTaskDOList 回灌文件任务DO
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveLoanRechargeFileTask(List<LoanRechargeTaskDO> loanRechargeTaskDOList) {
        daoFactory.getDao(ILoanRechargeTaskDao.class).saveAll(loanRechargeTaskDOList);
    }

    /**
     * 批量保存回灌文件详情
     *
     * @param loanLendFileDOList 回灌文件详情DO
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveLendFileDetails(List<LoanLendFileDO> lendFileDOList){
        String batchNo = lendFileDOList.get(0).getBatchNo();
        // 去重
        lendFileDOList = ClsCollectionUtil.removeDuplicatesByTwoFields(
                lendFileDOList,
                LoanLendFileDO::getBatchNo,
                LoanLendFileDO::getBillNo
        );
        // 提取订单号
        List<String> billNoList = ClsCollectionUtil.extractToList(
                lendFileDOList,
                LoanLendFileDO::getBillNo
        );
        // 提取Uid
        List<String> uidList = ClsCollectionUtil.extractToList(
                lendFileDOList,
                LoanLendFileDO::getUid
        );
        // 获取已保存的放款文件
        List<LoanLendFileDO> existLendFileDOList = daoFactory.getDao(ILoanLendFileDao.class)
                .findAllByCondition(
                        batchNo,
                        billNoList,
                        uidList
                );
        // 剔除已保存的账务文件
        lendFileDOList = ClsCollectionUtil.removeExisting(
                lendFileDOList,
                existLendFileDOList,
                LoanLendFileDO::getBillNo,
                LoanLendFileDO::getBillNo);

        // 保存放款文件
        daoFactory.getDao(ILoanLendFileDao.class).saveAll(lendFileDOList);
    }

    /**
     * 批量保存回灌文件详情
     *
     * @param loanFileDOList 回灌文件详情DO
     * @param loanTermFileDOList 回灌文件详情DO
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchLoanFileDetails(List<LoanFileDO> loanFileDOList,
                                     List<LoanTermFileDO> loanTermFileDOList){
        String batchNo = loanFileDOList.get(0).getBatchNo();
        // 去重
        loanFileDOList = ClsCollectionUtil.removeDuplicatesByTwoFields(
                loanFileDOList,
                LoanFileDO::getBatchNo,
                LoanFileDO::getBillNo
        );
        // 提取订单号
        List<String> billNoList = ClsCollectionUtil.extractToList(
                loanFileDOList,
                LoanFileDO::getBillNo
        );
        // 提取uid
        List<String> uidList = ClsCollectionUtil.extractToList(
                loanFileDOList,
                LoanFileDO::getUid
        );
        // 获取已保存的账务文件
        List<LoanFileDO> existLoanFileDOList = daoFactory.getDao(ILoanFileDao.class)
                .findAllByCondition(
                        batchNo,
                        billNoList,
                        uidList
                );
        // 剔除已保存的账务文件
        loanFileDOList = ClsCollectionUtil.removeExisting(
                loanFileDOList,
                existLoanFileDOList,
                LoanFileDO::getBillNo,
                LoanFileDO::getBillNo);

        // 保存账务文件
        daoFactory.getDao(ILoanFileDao.class).saveAll(loanFileDOList);

        // 保存账务分期
        daoFactory.getDao(ILoanTermFileDao.class).saveAll(loanTermFileDOList);

    }

    /**
     * 批量保存回灌文件详情
     *
     * @param loanFileDOList 回灌文件详情DO
     * @param loanTermFileDOList 回灌文件详情DO
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveCompensateFileDetails(List<LoanCompensateFileDO> loanCompensateFileDOS,
                                               List<LoanCompensateDetailFileDO> loanCompensateDetailFileDOS){
        String batchNo = loanCompensateFileDOS.get(0).getBatchNo();
        // ~ 分组聚合还款金额
        Map<String, List<LoanCompensateFileDO>> loanCompensateFileMap = loanCompensateFileDOS.stream()
                .collect(Collectors.groupingBy(this::getGroupByKey));

        // 提取代偿流水号
        List<String> bizKeys = ClsCollectionUtil.extractToList(
                loanCompensateFileDOS,
                LoanCompensateFileDO::getBizKey
        );
        // 提取uid
        List<String> uidList = ClsCollectionUtil.extractToList(
                loanCompensateFileDOS,
                LoanCompensateFileDO::getUid
        );
        // 获取已保存的还款文件
        List<LoanCompensateFileDO> existCompensateFileDOS = daoFactory.getDao(ILoanCompensateFileDao.class)
                .findAllByCondition(
                        batchNo,
                        bizKeys,
                        uidList
                );
        // ~ 已存在的更新还款金额
        existCompensateFileDOS.forEach(existCompensateFile->{
            int sum = loanCompensateFileMap.get(this.getGroupByKey(existCompensateFile)).stream().mapToInt(LoanCompensateFileDO::getCompensateAmount).sum();
            existCompensateFile.setCompensateAmount(existCompensateFile.getCompensateAmount() + sum);
        });
        // ~ 剔除已存在的
        Map<String, LoanCompensateFileDO> existMap = existCompensateFileDOS.stream()
                .collect(Collectors.toMap(this::getGroupByKey, Function.identity()));
        List<LoanCompensateFileDO> saveRepayFileDOList = loanCompensateFileMap.entrySet().stream()
                .filter(entry-> Objects.isNull(existMap.get(entry.getKey())))
                .map(entry -> {
                    List<LoanCompensateFileDO> compensateFileDOS = entry.getValue();
                    long count = compensateFileDOS.stream().map(LoanCompensateFileDO::getUid).distinct().count();
                    ExceptionUtils.checkArgument(count == 1, "同一还款流水号uid不唯一");
                    int sum = compensateFileDOS.stream().mapToInt(LoanCompensateFileDO::getCompensateAmount).sum();
                    LoanCompensateFileDO loanCompensateFileDO = compensateFileDOS.get(0);
                    loanCompensateFileDO.setCompensateAmount(sum);
                    return loanCompensateFileDO;
                }).collect(Collectors.toList());
        List<LoanCompensateFileDO> loanRepayFileDOS = ClsCollectionUtil.addAllIfNotNull(saveRepayFileDOList, existCompensateFileDOS);

        // 保存还款文件
        daoFactory.getDao(ILoanCompensateFileDao.class).saveAll(loanRepayFileDOS);

        // 保存还款分期文件
        daoFactory.getDao(ILoanCompensateDetailFileDao.class).saveAll(loanCompensateDetailFileDOS);
    }

    /**
     * 批量保存回灌文件详情
     *
     * @param loanRepayFileDOList 回灌文件详情DO
     * @param loanRepayDetailDOList 回灌文件详情DO
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveRepayFileDetails(List<LoanRepayFileDO> repayFileDOList,
                                          List<LoanRepayDetailDO> repayDetailDOList){
        String batchNo = repayFileDOList.get(0).getBatchNo();
        // ~ 分组聚合还款金额
        Map<String, List<LoanRepayFileDO>> repayFileMap = repayFileDOList.stream()
                .collect(Collectors.groupingBy(this::getGroupByKey));

        // 提取还款流水号
        List<String> repaySerialNoList = ClsCollectionUtil.extractToList(
                repayFileDOList,
                LoanRepayFileDO::getRepaySerialNo
        );
        // 提取uid
        List<String> uidList = ClsCollectionUtil.extractToList(
                repayFileDOList,
                LoanRepayFileDO::getUid
        );
        // 获取已保存的还款文件
        List<LoanRepayFileDO> existRepayFileDOList = daoFactory.getDao(ILoanRepayFileDao.class)
                .findAllByCondition(
                        batchNo,
                        repaySerialNoList,
                        uidList
                );
        // ~ 已存在的更新还款金额
        existRepayFileDOList.forEach(existRepayFileDO->{
                    int sum = repayFileMap.get(this.getGroupByKey(existRepayFileDO)).stream().mapToInt(LoanRepayFileDO::getRepayAmount).sum();
                    existRepayFileDO.setRepayAmount(existRepayFileDO.getRepayAmount() + sum);
                });
        // ~ 剔除已存在的
        Map<String, LoanRepayFileDO> existMap = existRepayFileDOList.stream()
                .collect(Collectors.toMap(this::getGroupByKey, Function.identity()));
        List<LoanRepayFileDO> saveRepayFileDOList = repayFileMap.entrySet().stream()
                .filter(entry-> Objects.isNull(existMap.get(entry.getKey())))
                .map(entry -> {
                    List<LoanRepayFileDO> loanRepayFileDOS = entry.getValue();
                    long count = loanRepayFileDOS.stream().map(LoanRepayFileDO::getUid).distinct().count();
                    ExceptionUtils.checkArgument(count == 1, "同一还款流水号uid不唯一");
                    int sum = loanRepayFileDOS.stream().mapToInt(LoanRepayFileDO::getRepayAmount).sum();
                    LoanRepayFileDO loanRepayFileDO = loanRepayFileDOS.get(0);
                    loanRepayFileDO.setRepayAmount(sum);
                    return loanRepayFileDO;
                }).collect(Collectors.toList());
        List<LoanRepayFileDO> loanRepayFileDOS = ClsCollectionUtil.addAllIfNotNull(saveRepayFileDOList, existRepayFileDOList);

        // 保存还款文件
        daoFactory.getDao(ILoanRepayFileDao.class).saveAll(loanRepayFileDOS);

        // 保存还款分期文件
        daoFactory.getDao(ILoanRepayDetailFileDao.class).saveAll(repayDetailDOList);
    }


    /**
     * 获取还款文件分组key
     *
     * @param fileDO fileDO
     * @return  key
     */
    private String getGroupByKey(LoanRepayFileDO fileDO) {
        return fileDO.getBatchNo()+fileDO.getRepaySerialNo();
    }

    /**
     * 获取还款文件分组key
     *
     * @param fileDO fileDO
     * @return  key
     */
    private String getGroupByKey(LoanCompensateFileDO fileDO) {
        return fileDO.getBatchNo()+fileDO.getBizKey();
    }

    /**
     * 更新放款文件、账务文件状态
     *
     * @param loanLendFileDOList
     * @param handleStatus
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveLendFileAndLoanFile(List<LoanLendFileDO> loanLendFileDOList,
                                        String handleStatus,
                                        String errorMsg){
        if (CollectionUtils.isEmpty(loanLendFileDOList)){
            return;
        }
        loanLendFileDOList.forEach(loanLendFileDO -> {
            loanLendFileDO.setHandleStatus(handleStatus);
            loanLendFileDO.setErrorMsg(errorMsg);
        });

        daoFactory.getDao(ILoanLendFileDao.class).saveAll(loanLendFileDOList);

        List<LoanFileDO> existLoanFileDOList = findLoanFileDOS(loanLendFileDOList);
        if (CollectionUtils.isNotEmpty(existLoanFileDOList)){
            existLoanFileDOList.forEach(loanFileDO -> {
                loanFileDO.setHandleStatus(handleStatus);
                loanFileDO.setErrorMsg(errorMsg);
            });
            daoFactory.getDao(ILoanFileDao.class).saveAll(existLoanFileDOList);
        }
    }

    /**
     * 更新还款文件、账务文件状态
     *
     * @param repayFileDOList 还款文件
     * @param handleStatus 状态
     * @param errorMsg 错误信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveRepayFileAndLoanFile(List<LoanRepayFileDO> repayFileDOList,
                                         String handleStatus,
                                         String errorMsg,
                                         Set<String> billNoSet){
        if (CollectionUtils.isEmpty(repayFileDOList)){
            return;
        }
        repayFileDOList.forEach(repayFileDO -> {
            repayFileDO.setHandleStatus(handleStatus);
            repayFileDO.setErrorMsg(errorMsg);
        });
        daoFactory.getDao(ILoanRepayFileDao.class).saveAll(repayFileDOList);

        List<LoanFileDO> existLoanFileDOList = findLoanFileDOSByRepayFile(repayFileDOList, billNoSet);
        if (CollectionUtils.isNotEmpty(existLoanFileDOList)){
            existLoanFileDOList.forEach(loanFileDO -> {
                loanFileDO.setHandleStatus(handleStatus);
                loanFileDO.setErrorMsg(errorMsg);
            });
            daoFactory.getDao(ILoanFileDao.class).saveAll(existLoanFileDOList);
        }
    }

    /**
     * 更新代偿文件、账务文件状态
     *
     * @param compensateFileDOList 还款文件
     * @param handleStatus 状态
     * @param errorMsg 错误信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveCompensateFile(List<LoanCompensateFileDO> compensateFileDOList,
                                         String handleStatus,
                                         String errorMsg){
        if (CollectionUtils.isEmpty(compensateFileDOList)){
            return;
        }
        compensateFileDOList.forEach(loanCompensateFileDO -> {
            loanCompensateFileDO.setHandleStatus(handleStatus);
            loanCompensateFileDO.setErrorMsg(errorMsg);
        });
        daoFactory.getDao(ILoanCompensateFileDao.class).saveAll(compensateFileDOList);
    }

    /**
     * 查询账务文件明细
     *
     * @param loanLendFileDOList 放款文件明细
     * @return 账务文件明细
     */
    private List<LoanFileDO> findLoanFileDOS(List<LoanLendFileDO> loanLendFileDOList) {
        String batchNo = loanLendFileDOList.get(0).getBatchNo();
        // 提取订单号
        List<String> billNoList = ClsCollectionUtil.extractToList(
                loanLendFileDOList,
                LoanLendFileDO::getBillNo
        );
        // 提取uid
        List<String> uidList = ClsCollectionUtil.extractToList(
                loanLendFileDOList,
                LoanLendFileDO::getUid
        );
        return daoFactory.getDao(ILoanFileDao.class).findAllByCondition(batchNo, billNoList, uidList);
    }

    /**
     * 查询账务文件明细
     *
     * @param repayFileDOList 还款文件
     * @return 账务文件明细
     */
    private List<LoanFileDO> findLoanFileDOSByRepayFile(List<LoanRepayFileDO> repayFileDOList,Set<String> billNoSet) {
        String batchNo = repayFileDOList.get(0).getBatchNo();
        // 提取订单号
        List<String> billNoList = new ArrayList<>(billNoSet);
        // 提取uid
        List<String> uidList = ClsCollectionUtil.extractToList(
                repayFileDOList,
                LoanRepayFileDO::getUid
        );
        return daoFactory.getDao(ILoanFileDao.class).findAllByCondition(batchNo, billNoList, uidList);
    }

    /**
     * 查询账务文件明细
     *
     * @param loanCompensateFileDOList 代偿文件
     * @return 账务文件明细
     */
    private List<LoanFileDO> findLoanFileDOSByCompensateFile(List<LoanCompensateFileDO> loanCompensateFileDOList) {
        // 提取uid
        List<String> uidList = ClsCollectionUtil.extractToList(
                loanCompensateFileDOList,
                LoanCompensateFileDO::getUid
        );

        String batchNo = loanCompensateFileDOList.get(0).getBatchNo();
        // 提取订单号
        List<String> billNoList = ClsCollectionUtil.extractToList(
                loanCompensateFileDOList,
                LoanCompensateFileDO::getBillNo
        );
        return daoFactory.getDao(ILoanFileDao.class).findAllByCondition(batchNo, billNoList, uidList);
    }

    /**
     * 更新文件回灌任务状态
     *
     * @param taskId 任务ID
     * @param handleStatus 处理状态
     */
    public void updateRechargeTaskStatus(Long taskId, String handleStatus){
        LoanRechargeTaskDO loanRechargeTaskDO = new LoanRechargeTaskDO();
        loanRechargeTaskDO.setId(taskId);
        loanRechargeTaskDO.setHandleStatus(handleStatus);
        daoFactory.getDao(ILoanRechargeTaskDao.class).saveAll(Collections.singletonList(loanRechargeTaskDO));
    }

    /**
     * 删除放款文件明细
     *
     * @param batchNo batchNo
     * @param deleteBatchSize deleteBatchSize
     */
    public void deleteLendFileDetails(String batchNo, Integer deleteBatchSize){
        List<Long> ids;
        do {
            ids = daoFactory.getDao(ILoanLendFileDao.class).findIdsByBatchNo(batchNo, deleteBatchSize);
            daoFactory.getDao(ILoanLendFileDao.class).deleteAllByIds(ids);
        } while (CollectionUtils.isNotEmpty(ids));
    }

    /**
     * deleteTermFileDetails
     *
     * @param batchNo batchNo
     * @param deleteBatchSize deleteBatchSize
     */
    public void deleteTermFileDetails(String batchNo, Integer deleteBatchSize){
        // 获取DAO实例
        ILoanTermFileDao termFileDao = daoFactory.getDao(ILoanTermFileDao.class);
        ILoanFileDao loanFileDao = daoFactory.getDao(ILoanFileDao.class);

        List<Long> ids;
        do {
            ids = termFileDao.findIdsByBatchNo(batchNo, deleteBatchSize);
            termFileDao.deleteAllByIds(ids);
        } while (CollectionUtils.isNotEmpty(ids));

        do {
            ids = loanFileDao.findIdsByBatchNo(batchNo, deleteBatchSize);
            loanFileDao.deleteAllByIds(ids);
        } while (CollectionUtils.isNotEmpty(ids));
    }

    /**
     * deleteRepayFileDetails
     *
     * @param batchNo batchNo
     * @param deleteBatchSize deleteBatchSize
     */
    public void deleteRepayFileDetails(String batchNo, Integer deleteBatchSize){
        ILoanRepayDetailFileDao repayDetailFileDao = daoFactory.getDao(ILoanRepayDetailFileDao.class);
        ILoanRepayFileDao repayFileDao = daoFactory.getDao(ILoanRepayFileDao.class);
        List<Long> ids;
        do {
            ids = repayDetailFileDao.findIdsByBatchNo(batchNo, deleteBatchSize);
            repayDetailFileDao.deleteAllByIds(ids);
        } while (CollectionUtils.isNotEmpty(ids));

        do {
            ids = repayFileDao.findIdsByBatchNo(batchNo, deleteBatchSize);
            repayFileDao.deleteAllByIds(ids);
        } while (CollectionUtils.isNotEmpty(ids));
    }

    /**
     * 删除代偿文件明细
     *
     * @param batchNo batchNo
     * @param deleteBatchSize deleteBatchSize
     */
    public void deleteCompensateFileDetails(String batchNo, Integer deleteBatchSize){
        ILoanCompensateDetailFileDao iLoanCompensateDetailFileDao = daoFactory.getDao(ILoanCompensateDetailFileDao.class);
        ILoanCompensateFileDao iLoanCompensateFileDao = daoFactory.getDao(ILoanCompensateFileDao.class);
        List<Long> ids;
        do {
            ids = iLoanCompensateDetailFileDao.findIdsByBatchNo(batchNo, deleteBatchSize);
            iLoanCompensateDetailFileDao.deleteAllByIds(ids);
        } while (CollectionUtils.isNotEmpty(ids));

        do {
            ids = iLoanCompensateFileDao.findIdsByBatchNo(batchNo, deleteBatchSize);
            iLoanCompensateFileDao.deleteAllByIds(ids);
        } while (CollectionUtils.isNotEmpty(ids));
    }

}
