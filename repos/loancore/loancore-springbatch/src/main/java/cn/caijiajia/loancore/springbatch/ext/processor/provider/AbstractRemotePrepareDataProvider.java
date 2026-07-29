package cn.caijiajia.loancore.springbatch.ext.processor.provider;

import cn.caijiajia.loancore.springbatch.config.ErrorResponseEnum;
import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.*;
import cn.caijiajia.loancore.springbatch.file.FileHandlerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.File;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author zfl
 * @date 2024/10/17 19:37
 */
@Slf4j
public abstract class AbstractRemotePrepareDataProvider<KEY, T> implements IRemotePrepareDataProvider {

    @Autowired
    private BatchJobDataRepo batchJobDataRepo;
    @Autowired
    private FileHandlerService fileHandlerService;
    @Autowired
    @Qualifier(SpringBatchBeanUtil.JDBC_TEMPLATE)
    @Value("${charset:utf-8}")
    protected String charset = "utf-8";
    @Value("${lineBreak:\n}")
    protected String lineBreak = "\n";

    private static final String defaultDataBaseName = "ds_0";

    @Override
    public void prepare(JobExecution jobExecution, Set<StepExecution> stepExecutions, String databaseName, JdbcTemplate jdbcTemplate) {
        try {
            FileOssConfig fileOssConfig = getFileOssConfig(jobExecution);
            // ~ 获取调度任务参数
            Map<String, String> parameters = loadJobParameters(jobExecution);
            // ~ 读取数据
            String date = (new SimpleDateFormat("yyyyMMdd")).format(fileOssConfig.getBatchDate());
            String filePath = new StringBuilder(fileOssConfig.getFolderName()).append(File.separator).append(date).append(File.separator).append(databaseName).append(File.separator).toString();
            List<String> tableShardingValue = getTableShardingValue(databaseName);
            for (String tableIndex : tableShardingValue) {
                Long position = 0L;
                T offset = null;
                int fileNum = 1;
                long currentFileSize = 0L;
                String jobDataNo = UUID.randomUUID().toString();
                while (true) {
                    QueryKeyResult<KEY, T> query = loadKeys(
                            offset,
                            fileOssConfig.getReadeSize(),
                            databaseName,
                            tableIndex,
                            jdbcTemplate,
                            parameters
                    );
                    if (Objects.isNull(query) || CollectionUtils.isEmpty(query.getKeys())) {
                        break;
                    }
                    offset = query.getOffset();
                    List<KEY> keys = query.getKeys();
                    // ~ 如果文件达到最大，写换到下一个文件
                    currentFileSize += keys.size();
                    if (currentFileSize >= fileOssConfig.getMaxFileSize()) {
                        fileNum++;
                        position = 0L;
                        currentFileSize = Long.parseLong(String.valueOf(keys.size()));
                        jobDataNo = UUID.randomUUID().toString();
                    }
                    String fileName = getFileName(stepExecutions, filePath, tableIndex, fileNum);
                    // ~ 第一次读取数据时保存文件信息
                    if (position == 0L) {
                        BatchJobData batchJobData = buildBatJobData(jobExecution, fileName, fileOssConfig, stepExecutions,
                                databaseName, tableIndex, jobDataNo, currentFileSize);
                        batchJobDataRepo.batchInsert(Lists.newArrayList(batchJobData));
                    } else {
                        batchJobDataRepo.updateFileSize(jobDataNo, currentFileSize, databaseName);
                    }
                    log.debug("准备生成数据库表KEY值集合文件{}.", fileName);
                    // ~ 写文件
                    position = writeFile(fileOssConfig, position, keys, fileName);
                    log.debug("当前写入后游标:{},文件名:{}", position, fileName);
                }

            }
        } catch (Exception exception) {
            log.error("创建主键键值文件失败！", exception);
            throw new CjjServerException(ErrorResponseEnum.CREATE_KEYS_FILE_ERROR.getCode(), ErrorResponseEnum.CREATE_KEYS_FILE_ERROR.getMsgTemplate(), exception);
        }
    }

    /**
     * 生成文件名
     *
     * @param stepExecutions 步骤名
     * @param filePath       文件路径
     * @param tableIndex     表编号
     * @param fileNum        文件序号
     * @return 文件名
     */
    private static String getFileName(Set<StepExecution> stepExecutions, String filePath, String tableIndex, int fileNum) {
        return filePath + (StringUtils.isEmpty(tableIndex) ? "0" : tableIndex) + File.separator + stepExecutions.iterator().next().getStepName().split(StringPool.COLON)[0] + "." + fileNum + ".keys";
    }

    /**
     * 写文件
     *
     * @param fileOssConfig 文件配置
     * @param position      文件当前游标
     * @param keys          待写入文件内容
     * @param fileName      文件名
     * @return 写入后行数
     * @throws Exception e
     */
    private Long writeFile(FileOssConfig fileOssConfig, Long position, List<KEY> keys, String fileName) throws Exception {
        if (!fileHandlerService.doesObjectExist(fileOssConfig.getBucketName(), fileName, fileOssConfig.getFileType())) {
            log.info("Keys file does not exist, Create it.");
            this.fileHandlerService.createBatchTmpFile(fileOssConfig.getBucketName(), fileName, fileOssConfig.getFileType());
        } else {
            log.info("Keys file exist, Overwrite file.");
            if (position == 0L) {
                this.fileHandlerService.delete(fileOssConfig.getBucketName(), fileName, fileOssConfig.getFileType());
                this.fileHandlerService.createBatchTmpFile(fileOssConfig.getBucketName(), fileName, fileOssConfig.getFileType());
            }
        }
        position = this.writeKeysFile(fileOssConfig, keys, fileName, position);
        return position;
    }


    protected Long writeKeysFile(FileOssConfig fileOssConfig, List<KEY> keys, String fileName, Long position) throws Exception {
        byte[] lineBreakBytes = this.lineBreak.getBytes(this.charset);
        for (Iterator<KEY> var11 = keys.iterator(); var11.hasNext(); position = this.fileHandlerService.append(fileOssConfig.getBucketName(), fileName, fileOssConfig.getFileType(), ByteBuffer.wrap(lineBreakBytes), position)) {
            KEY key = var11.next();
            byte[] bytes;
            if (key instanceof String) {
                bytes = ((String) key).getBytes(this.charset);
            } else {
                bytes = JSONObject.toJSONString(key).getBytes(this.charset);
            }

            position = this.fileHandlerService.append(fileOssConfig.getBucketName(), fileName, fileOssConfig.getFileType(), ByteBuffer.wrap(bytes), position);
        }

        return this.fileHandlerService.refresh(fileOssConfig.getBucketName(), fileName, fileOssConfig.getFileType(), position);

    }

    protected abstract QueryKeyResult<KEY, T> loadKeys(T minOffset,
                                                       Integer limitSize,
                                                       String databaseName,
                                                       String tableIndex,
                                                       JdbcTemplate jdbcTemplate,
                                                       Map<String, String> parameters);

    protected List<String> getTableShardingValue(String databaseName) {
        return Lists.newArrayList("");
    }

    /**
     * 是否默认数据库
     *
     * @param databaseName 数据库名称
     * @return true/false
     */
    protected boolean isDefaultDatabase(String databaseName) {
        return defaultDataBaseName.equals(databaseName);
    }

    /**
     * 加载作业参数
     *
     * @param jobExecution 作业执行对象
     * @return 作业参数
     */
    private Map<String, String> loadJobParameters(JobExecution jobExecution) {
        Map<String, String> jobParameters = Maps.newHashMap();
        jobExecution.getJobParameters().getParameters().forEach((k, v) -> jobParameters.put(k, v.getValue().toString()));
        return jobParameters;
    }

    protected abstract FileOssConfig getFileOssConfig(JobExecution jobExecution);

    private BatchJobData buildBatJobData(JobExecution jobExecution, String filePath, FileOssConfig fileOssConfig,
                                         Set<StepExecution> stepExecutions, String databaseName, String tableIndex,
                                         String jobDataNo, Long fileSize) {
        Optional<String> first = stepExecutions.stream().filter(s -> BatchStatus.STARTING.equals(s.getStatus())).map(StepExecution::getStepName).findFirst();
        BatchJobData batJobData = new BatchJobData();
        batJobData.setNo(jobDataNo);
        batJobData.setJobInstanceId(jobExecution.getJobInstance().getInstanceId());
        batJobData.setJobName(jobExecution.getJobInstance().getJobName());
        batJobData.setFilePath(filePath);
        batJobData.setDataKeys("");
        batJobData.setBuckName(fileOssConfig.getBucketName());
        batJobData.setFileType(fileOssConfig.getFileType());
        batJobData.setProcessMessage("");
        batJobData.setShardNum(databaseName);
        batJobData.setPosition(0L);
        batJobData.setProcessStatus(BatchJobProcessStatus.INIT);
        String stepName = first.orElseThrow(() -> new RuntimeException("获取步骤名异常"));
        batJobData.setStepName(stepName.split(StringPool.COLON)[0]);
        batJobData.setTableIndex(tableIndex);
        batJobData.setFileSize(fileSize);
        return batJobData;
    }

}
