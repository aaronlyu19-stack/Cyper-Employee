package cn.caijiajia.loancore.loancorebatch;

import cn.caijiajia.loancore.common.constant.DailyParameterConstant;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.dal.dao.ILoanRechargeTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRechargeTaskDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.loancorebatch.processor.daily.LoanRechargeJobConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * LoanRechargeService 回灌
 * @description: LoanRechargeService
 * @author: zfl
 * @create: 2025-08-26 21:35
 **/
@Slf4j
@Service
public class LoanRechargeService {

    @Value("${rechargePodSize:3}")
    private String rechargePodSize;

    @Autowired
    private CutDayService cutDayService;

    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    private Configs configs;


    /**
     * 运行
     * @param source source
     * @param batchNo batchNo
     * @param assetId assetId
     * @param retryFlag retryFlag
     * @param shardingItem shardingItem
     */
    public void run(String source, String batchNo, String assetId, String retryFlag, Integer shardingItem) {
        // 账务文件类型准备完成后执行日切
        final boolean isAllFileReady = isAllFileReady(source, batchNo);
        if (!isAllFileReady){
            log.warn("来源：{} 批次号:{} 账务文件类型未全部准备完成，请稍后重试", source, batchNo);
            return;
        }

        // 任务状态置处理中
        daoFactory.getDao(ILoanRechargeTaskDao.class).updateHandleStatus(batchNo, FileTaskStatusEnum.READY.name(), FileTaskStatusEnum.PROCESSING.name());

        // 文件全部准备完成，执行日切
        dailyRun(source, assetId, batchNo, retryFlag, shardingItem);

        // 任务状态置成功
        daoFactory.getDao(ILoanRechargeTaskDao.class).updateHandleStatus(batchNo, FileTaskStatusEnum.PROCESSING.name(), FileTaskStatusEnum.SUCCESS.name());
        return ;
    }

    /**
     * 判断账务文件类型是否全部准备完成
     *
     * @param source 来源
     * @param batchNo 批次号
     * @return true/false
     */
    private boolean isAllFileReady(String source,
                                   String batchNo) {

        List<LoanRechargeTaskDO> rechargeTaskList = daoFactory
                .getDao(ILoanRechargeTaskDao.class)
                .findRechargeTaskList(
                        batchNo,
                        Arrays.asList(FileTaskStatusEnum.READY.name(), FileTaskStatusEnum.PROCESSING.name())
                );

        // 账务文件类型未全部准备完成，则返回失败
        List<String> needFileTypes = configs.getLoanFileRechargeConfig().getSourceFileTypeMapping().get(source);
        return ClsCollectionUtil.fieldsEqual(
                needFileTypes,
                rechargeTaskList,
                Function.identity(),
                LoanRechargeTaskDO::getFileType
        );
    }

    /**
     * dailyRun
     *
     * @param source 来源
     * @param assetId 资金包
     * @param batchNo 批次号
     * @param shardingItem 分片
     */
    private void dailyRun(String source,
                          String assetId,
                          String batchNo,
                          String retryFlag,
                          Integer shardingItem) {
        Map<String, String> extParameters = new HashMap<>();
        extParameters.put(DailyParameterConstant.SOURCE, source);
        extParameters.put(DailyParameterConstant.ASSET_ID, assetId);
        extParameters.put(DailyParameterConstant.BATCH_NO, batchNo);
        extParameters.put(DailyParameterConstant.RETRY_FLAG, retryFlag);

        cutDayService.run(
                shardingItem,
                rechargePodSize,
                LoanRechargeJobConfig.JOB_NAME,
                extParameters
        );
    }

}
