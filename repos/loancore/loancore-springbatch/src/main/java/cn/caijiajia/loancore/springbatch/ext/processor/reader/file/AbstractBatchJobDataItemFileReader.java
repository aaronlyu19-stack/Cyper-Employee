package cn.caijiajia.loancore.springbatch.ext.processor.reader.file;

import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.loancore.springbatch.config.ErrorResponseEnum;
import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.data.BatchJobDataRepoProxy;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import cn.caijiajia.loancore.springbatch.file.FileHandlerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.support.AbstractItemCountingItemStreamItemReader;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * @author zfl
 * @date 2024/10/16 19:12
 */
@Slf4j
public abstract class AbstractBatchJobDataItemFileReader<T, R> extends AbstractItemCountingItemStreamItemReader<ProcessData<T, R>> implements BeanNameAware {
    @Autowired
    protected FileHandlerService fileHandlerService;

    @Value("${charset:utf-8}")
    protected String charset = "utf-8";
    protected BufferedReader reader;
    @Value("#{stepExecution}")
    protected StepExecution stepExecution;
    @Autowired
    private BatchJobDataRepoProxy batchJobDataRepoProxy;
    @Autowired
    private AppInfo appInfo;
    @Autowired
    protected SpringBatchBeanUtil springBatchBeanUtil;

    private final Integer theadNum;
    private final Integer podNum;
    private BatchJobData jobData;


    public AbstractBatchJobDataItemFileReader(Integer theadNum, Integer podNum) {
        this.theadNum = theadNum;
        this.podNum = podNum;
        this.setName(this.getClass().getSimpleName());
    }

    @Override
    protected void doOpen() {

    }

    protected void open() throws Exception {
        long instanceId = stepExecution.getJobExecution().getJobInstance().getInstanceId();
        String stepName = stepExecution.getStepName();
        String stepNamePrefix = this.getStepNamePrefix(stepName);
        List<String> shardNum = getShardNum(stepName);
        int dbNum = 0;

        do {
            jobData = batchJobDataRepoProxy.takeInitJobData(instanceId, appInfo.getHostIp(), stepNamePrefix, shardNum.get(dbNum), 1);
            if (Objects.isNull(jobData)) {
                dbNum++;
            }
        } while (Objects.isNull(jobData) && dbNum < shardNum.size());

        if (Objects.isNull(jobData)) {
            if (reader != null) {
                reader = null;
            }
            return;
        }
        log.info("【cut_day】,reader:jobDateId:{},shardNum:{},stepName:{}", jobData.getId(), jobData.getShardNum(), stepExecution == null ? null : stepExecution.getStepName());
        InputStream inputStream = fileHandlerService.read(jobData.getBuckName(), jobData.getFilePath(), jobData.getFileType());

        this.reader = new BufferedReader(new InputStreamReader(inputStream, this.charset));
        int i;

        if (Objects.nonNull(jobData.getPosition())) {
            for (i = 0; i < jobData.getPosition(); ++i) {
                String s = this.reader.readLine();
                log.info("跳过的行号:{},内容:{}", i, s);

            }
            log.info("断点续批，跳转到第{}行。", jobData.getPosition());
        }
    }


    protected ProcessData<T, R> doRead() throws Exception {
        try {
            String line;
            if (this.reader == null || (line = this.reader.readLine()) == null) {
                this.open();
                if (this.reader == null) {
                    return null;
                }
                line = this.reader.readLine();
                if (line == null) {
                    return null;
                }
            }
            T detail = this.transform(line, jobData);
            ProcessData<T, R> processData = new ProcessData<>();
            jobData.setPosition(jobData.getPosition() + 1);
            log.info("【cut_day】,reader:jobDateId:{},shardNum:{},tableIndex:{},stepName:{},position:{}",
                    jobData.getId(), jobData.getShardNum(), jobData.getTableIndex(), stepExecution == null ? null : stepExecution.getStepName(), jobData.getPosition());
            processData.setPosition(jobData.getPosition());
            processData.setFileSize(jobData.getFileSize());
            processData.setReadData(detail);
            processData.setBatchJobDateId(jobData.getId());
            processData.setShardNum(jobData.getShardNum());
            return processData;
        } catch (Exception e) {
            log.error("读取文件出错", e);
            throw e;
        }
    }

    protected abstract T transform(String key, BatchJobData jobData);

    protected void doClose() {
    }

    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        super.update(executionContext);
    }

    public String getCharset() {
        return this.charset;
    }

    public void setCharset(String charset) {
        this.charset = charset;
    }

    public void setBeanName(String name) {
        this.setName(this.getClass().getSimpleName());
    }


    protected String getStepNamePrefix(String stepName) {
        String[] split = stepName.split(StringPool.COLON);
        return split[0];
    }

    protected List<String> getShardNum(String stepName) {
        List<String> dataSourceNames = Lists.newArrayList(springBatchBeanUtil.getAllJdbcTemplateMap().keySet());
        String[] split = stepName.split(StringPool.COLON);
        String podIndex = split[1].split(StringPool.UNDERSCORE)[1];
        String theadIndex = split[1].split(StringPool.UNDERSCORE)[2];
        int stepExecutionIndex = Integer.parseInt(podIndex) * theadNum + Integer.parseInt(theadIndex);
        return this.getShardNum(dataSourceNames, podNum * theadNum, stepExecutionIndex);
    }

    protected List<String> getShardNum(List<String> dataSourceNames, int stepExecutionNum, int stepExecutionIndex) {
        if (dataSourceNames.size() >= stepExecutionNum) {

            List<String> result = new ArrayList<>();
            for (int i = stepExecutionIndex; i < dataSourceNames.size(); i += stepExecutionNum) {
                result.add(dataSourceNames.get(i));
            }
            return result;
        } else {
            return Lists.newArrayList(dataSourceNames.get(stepExecutionIndex % dataSourceNames.size()));
        }
    }

    private static void downloadFile(InputStream inputStream, String filePath) throws IOException {
        String replace = filePath.replace("SHUHE/loancorejob/data/test/20241023/", " ");
        String savePath = "/Users/fulongzhang/Desktop/" + replace.replace("/", "_") + "test.keys";
        try (BufferedInputStream in = new BufferedInputStream(inputStream);
             FileOutputStream out = new FileOutputStream(savePath)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer, 0, buffer.length)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }

    public void downLoadFile() throws Exception {
        List<String> shardNum = Lists.newArrayList("ds_1", "ds_0");
        while (true) {
            int dbNum = 0;
            do {

                jobData = batchJobDataRepoProxy.takeInitJobData(178L, appInfo.getHostIp(), "slaveStepNew", shardNum.get(dbNum), 1);
                if (Objects.isNull(jobData)) {
                    dbNum++;
                }
            } while (Objects.isNull(jobData) && dbNum < shardNum.size());

            if (Objects.isNull(jobData)) {
                return;
            }
            InputStream inputStream = fileHandlerService.read(jobData.getBuckName(), jobData.getFilePath(), jobData.getFileType());
            downloadFile(inputStream, jobData.getFilePath());
        }

    }

    @Override
    protected void jumpToItem(int itemIndex) {

    }
}
