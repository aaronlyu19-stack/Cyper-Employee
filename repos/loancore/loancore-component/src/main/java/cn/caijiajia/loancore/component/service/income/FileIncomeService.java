package cn.caijiajia.loancore.component.service.income;

import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.common.resp.FileIncomeNoticeResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.LoanFileRechargeConfig;
import cn.caijiajia.loancore.component.bo.income.FileIncomeBO;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.mapper.LoanFileIncomeMapper;
import cn.caijiajia.loancore.component.service.file.OssFileService;
import cn.caijiajia.loancore.component.util.SchedulerUtils;
import cn.caijiajia.loancore.dal.dao.ILoanRechargeTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRechargeTaskDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件入账
 *
 * @author wangzhicheng
 **/
@Slf4j
@Service
public class FileIncomeService {

    @Autowired
    @Setter
    private Configs configs;

    @Autowired
    private OssFileService ossFileService;

    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    /**
     * 文件入账通知
     *
     * @param batchNo 批次号
     * @param fileIncomeBOList 文件入账BO
     * @return 文件入账通知响应
     */
    public FileIncomeNoticeResp fileIncomeNotice(String batchNo,
                                                 List<FileIncomeBO> fileIncomeBOList){
        // 回灌文件任务幂等判断
        List<FileIncomeBO> rechargeFileTaskDOList = filterExistFileIncomeBO(batchNo, fileIncomeBOList);
        if (CollectionUtils.isEmpty(rechargeFileTaskDOList)){
            return buildSuccessResponse(batchNo);
        }
        // 回灌文件入账任务初始化
        saveRechargeFileTasks(fileIncomeBOList);
        // 异步处理回灌文件任务
        scheduleFileProcessing(batchNo);
        // 返回成功响应
        return buildSuccessResponse(batchNo);
    }

    /**
     * 过滤已存在的文件入账BO
     *
     * @param batchNo 批次号
     * @param fileIncomeBOList 文件入账BO
     * @return 文件入账BO
     */
    private List<FileIncomeBO> filterExistFileIncomeBO(String batchNo,
                                                       List<FileIncomeBO> fileIncomeBOList) {
        List<LoanRechargeTaskDO> existFileTaskDOList = daoFactory.getDao(ILoanRechargeTaskDao.class).findRechargeTaskList(batchNo);
        fileIncomeBOList = ClsCollectionUtil.removeExisting(
                fileIncomeBOList,
                existFileTaskDOList,
                FileIncomeBO::getFileType,
                LoanRechargeTaskDO::getFileType
        );
        return fileIncomeBOList;
    }

    /**
     * 返回成功响应
     *
     * @param batchNo 批次号
     * @return 文件入账通知响应
     */
    private FileIncomeNoticeResp buildSuccessResponse(String batchNo) {
        FileIncomeNoticeResp noticeResp = new FileIncomeNoticeResp()
                .setBatchNo(batchNo)
                .setHandleStatus(FileTaskStatusEnum.SUCCESS.name());
        return FileIncomeNoticeResp.newSuccessResp(noticeResp);
    }

    /**
     * 保存回灌文件入账任务
     *
     * @param fileIncomeBOList 文件入账BO
     */
    private void saveRechargeFileTasks(List<FileIncomeBO> fileIncomeBOList) {
        List<LoanRechargeTaskDO> rechargeFileTaskDOList = LoanFileIncomeMapper.INSTANCE.convertLoanRechargeFileTaskDOList(fileIncomeBOList);
        loanFileIncomeRepositoryProxy.batchSaveLoanRechargeFileTask(rechargeFileTaskDOList);
    }

    /**
     * 异步处理回灌文件任务
     * 
     * @param batchNo 批次号
     */
    public void scheduleFileProcessing(String batchNo){
        // 获取初始化文件入账任务
        List<FileIncomeBO> fileIncomeBOList = getFileIncomeTasks(batchNo, FileTaskStatusEnum.INIT.name());
        try {
            SchedulerUtils.asyncExecute(
                    fileIncomeBOList,
                    fileIncomeBOList.size(),
                    10,
                    this::syncFileIncomeDetail);
        }catch (InterruptedException ex){
            log.error("scheduleFileProcessing interrupted", ex);
        }
    }

    /**
     * 账务文件批次清理
     * deleteFlag: N-不删除，重置文件处理状态, Y-文件清批重跑
     *
     * @param batchNo 批次号
     * @param deleteFlag 删除标记
     * @param sourceStatus 处理状态
     */
    public void scheduleRetryFailFile(String batchNo,
                                      String deleteFlag,
                                      String sourceStatus){
        // 获取任务
        List<FileIncomeBO> fileIncomeBOList = getFileIncomeTasks(batchNo, sourceStatus);
        if (Indicator.N.name().equals(deleteFlag)){
            // 重置任务状态
            List<Long> taskIds = fileIncomeBOList
                    .stream()
                    .map(FileIncomeBO::getTaskId)
                    .collect(Collectors.toList());
            daoFactory.getDao(ILoanRechargeTaskDao.class).updateHandleStatus(taskIds, FileTaskStatusEnum.READY.name());
            return;
        }
        try {
            SchedulerUtils.asyncExecute(
                    fileIncomeBOList,
                    fileIncomeBOList.size(),
                    10,
                    this::deleteAndRsyncFileDetails);
        }catch (InterruptedException ex){
            log.error("scheduleFileProcessing interrupted", ex);
        }
    }

    /**
     * 同步文件入账明细
     *
     * @param fileIncomeBO 文件入账BO
     */
    public void syncFileIncomeDetail(FileIncomeBO fileIncomeBO){
        try {
            LoanFileRechargeConfig loanFileConfig = configs.getLoanFileRechargeConfig();
            String bucketName = fileIncomeBO.getBucketName();
            String day = DateUtil.convertString(LocalDate.now().minusDays(1), DateUtil.YYYY_MM_DD);
            String filePath = StringUtils.join(
                    loanFileConfig.getFilePathPrefix(),
                    CommonSymbolConstant.SLASH, day,
                    CommonSymbolConstant.SLASH , fileIncomeBO.getBatchNo()
            );
            Integer batchSize = loanFileConfig.getBatchSize();
            String filePrefix = fileIncomeBO.getFileType().toLowerCase();

            FileIncomeHandler incomeHandler = FileIncomeHandlerFactory.getHandler(fileIncomeBO.getFileType());

            // 文件入账任务置处理中
            loanFileIncomeRepositoryProxy.updateRechargeTaskStatus(fileIncomeBO.getTaskId(), FileTaskStatusEnum.PROCESSING.name());

            // 保存文件入账明细
            ossFileService.processOssFilesInBatchesWithAccont(
                    bucketName,
                    filePath,
                    filePrefix,
                    batchSize,
                    incomeHandler::saveFileDetails);
            // 任务状态置READY
            checkAndReadyFileIncomeTaskStatus(fileIncomeBO);
        }catch (Exception ex){
            log.error("syncFileIncomeDetail error", ex);
            // 任务状态置FAIL
            loanFileIncomeRepositoryProxy.updateRechargeTaskStatus(fileIncomeBO.getTaskId(), FileTaskStatusEnum.FAIL.name());
        }
    }

    /**
     * deleteAndRsyncFileDetails
     *
     * @param fileIncomeBO fileIncomeBO
     */
    public void deleteAndRsyncFileDetails(FileIncomeBO fileIncomeBO){
        try {
            LoanFileRechargeConfig loanFileConfig = configs.getLoanFileRechargeConfig();
            Integer batchSize = loanFileConfig.getDeleteBatchSize();

            FileIncomeHandler incomeHandler = FileIncomeHandlerFactory.getHandler(fileIncomeBO.getFileType());
            // 删除文件入账明细
            incomeHandler.deleteAllByBatchNo(fileIncomeBO.getBatchNo(), batchSize);
            // 重跑文件入账明细
            syncFileIncomeDetail(fileIncomeBO);
        }catch (Exception ex){
            log.error("deleteFileIncomeDetails error", ex);
            // 任务状态置FAIL
            loanFileIncomeRepositoryProxy.updateRechargeTaskStatus(fileIncomeBO.getTaskId(), FileTaskStatusEnum.FAIL.name());
        }
    }

    /**
     * 校验文件入账任务状态后置为READY
     *
     * @param fileIncomeBO 文件入账BO
     */
    private void checkAndReadyFileIncomeTaskStatus(FileIncomeBO fileIncomeBO){
        // 总条数核对
        FileIncomeHandler handler = FileIncomeHandlerFactory.getHandler(fileIncomeBO.getFileType());
        Long detailCount = handler.countByCondition(fileIncomeBO.getBatchNo());
        ExceptionUtils.checkArgument(Objects.equals(detailCount, fileIncomeBO.getTotalCount()), ErrorResponseEnum.FILE_TOTAL_COUNT_ERROR);

        // 更新文件入账任务状态
        loanFileIncomeRepositoryProxy.updateRechargeTaskStatus(fileIncomeBO.getTaskId(), FileTaskStatusEnum.READY.name());
    }

    /**
     * 查询初始化文件入账任务
     *
     * @param batchNo 批次号
     * @param handleStatus 处理状态
     * @return 文件入账BO
     */
    private List<FileIncomeBO> getFileIncomeTasks(String batchNo, String handleStatus) {
        List<LoanRechargeTaskDO> loanRechargeTaskDOList = daoFactory.getDao(ILoanRechargeTaskDao.class)
                .findRechargeTaskList(
                        batchNo,
                        Collections.singletonList(handleStatus)
                );
        return LoanFileIncomeMapper.INSTANCE.convertFileIncomeBOList(loanRechargeTaskDOList);
    }
}
