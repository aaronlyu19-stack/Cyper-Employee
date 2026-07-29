package cn.caijiajia.fundcore.service.fileprocessor;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.RecSummaryStatus;
import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessBo;
import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessContext;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.enums.fileprocessor.FileProcessorTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.domain.fundrecon.FundReconciliationSummary;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.amazonaws.util.StringInputStream;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static cn.caijiajia.fundrecon.constant.ErrorConstant.*;

/**
 * @desc ：文件 加工器
 * @auth ：majc
 * @date ：2023/8/17
 **/
@Slf4j
@Component
public abstract class AbstractFileProcessor implements FileProcessor {

    @Value("${aws.s3.bucketName.bankgateway}")
    protected String defaultBucketName;
    @Autowired(required = false)
    private S3Service s3Service;

    // 文本分割标识
    protected static final String PARTITION = "|";
    // 文件路径分割标识
    protected static final String FILE_PATH_PARTITION = "/";

    @Autowired
    protected FileProcessorRecordHandler fileProcessorRecordHandler;
    @Autowired
    private List<AbstractFileProcessor> fileProcessors;
    @Resource(name = "repayPlanFileProcessor")
    private RepayPlanFileProcessor repayPlanFileProcessor;

    @Override
    public void handle(FileProcessBo fileProcessBo) {
        FileProcessContext context = new FileProcessContext();
        BeanUtils.copyProperties(fileProcessBo, context);
        context.setFileDate(DateUtils.stringToDate(fileProcessBo.getFileDate(), DateStyle.YYYYMMDD));
        FundReconciliationSummary summary = fileProcessorRecordHandler.getBySummaryOrderDate(context.getFileDate(), context.getFileType().name(), context.getBank());
        try {
            if (summary!= null && context.getReset()) {
                summary.setStatus(RecSummaryStatus.INIT.name());
                fileProcessorRecordHandler.updateSummaryStatus(summary.getId(), RecSummaryStatus.INIT);
            }
            if (ifDone(summary)) {
                log.info("数据已完成加工，请勿重复调用,{}", JSON.toJSONString(summary));
                return;
            }

            process(context);

        } catch (Exception e) {
            log.warn("异常,{}", JSON.toJSONString(context), e);
        }
    }

    private void process(FileProcessContext context) {
        String bucketName = getBucket();
        // 获取文件名
        String fileName = srcFileName(context);
        // 检测文件是否存在
        checkFile(bucketName, fileName, context);

        // 记录读取文件的总记录数
        AtomicInteger fileReadCount = new AtomicInteger(0);
        List<StringBuilder> dataList = new ArrayList<>();

        // 标记处理中
        Long summaryId = fileProcessorRecordHandler.saveSummary(context);

        // 读取 服务器文件
        // 每读取N条，进行一次保存（会存储在上下文中，并在保存后清空）
        read(bucketName, fileName, context, store(context, fileReadCount, dataList));
        log.info("文件加工器，组装数据完成，组装数据总数:{}", fileReadCount.decrementAndGet());
        // 写入到目标文件
        write(bucketName, dtsFileName(context), dataList, context);

        // 标记处理中
        fileProcessorRecordHandler.updateSummaryStatus(summaryId, RecSummaryStatus.INIT, RecSummaryStatus.DONE);
    }

    private void write(String bucketName, String dtaFileName, List<StringBuilder> dataList, FileProcessContext context) {
        String join = Joiner.on(CommonConstant.LINE_SEPERATOR).join(dataList);
        log.info("文件加工器，开始上传,文件路径：{}", dtaFileName);
        uploadStrings(bucketName, dtaFileName, context.getEncoding(), join);
    }

    /**
     * 上传字符串到S3服务器
     *
     * @param fileName
     * @param contentType
     * @param fileContent
     * @return
     */
    protected boolean uploadStrings(String bucketName, String fileName, String contentType, String fileContent) {
        try (InputStream is = new StringInputStream(fileContent)) {
            return s3Service.uploadFile(bucketName, fileName, is, contentType);
        } catch (Exception ex) {
            log.warn("S3文件上传失败", ex);
            return false;
        }
    }


    /**
     * 读取s3数据
     *
     * @param bucketName
     * @param fileName
     * @param context
     * @param consumer
     */
    private void read(String bucketName, String fileName, FileProcessContext context, Consumer<String> consumer) {
        String charsetName = context.getEncoding();
        try (InputStream inputStream = s3Service.downloadFile(bucketName, fileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, charsetName))) {
            String line;
            AtomicInteger fileReadCount = new AtomicInteger(0);
            while (!Strings.isNullOrEmpty(line = reader.readLine())) {
                try {
                    if (fileReadCount.getAndIncrement() == 0) {
                        context.setHeads(buildHeads(line));
                        continue;
                    }
                    log.info("文件加工器，行内容：{},{}", fileReadCount.incrementAndGet(), line);
                    consumer.accept(line);
                } catch (Exception e) {
                    log.warn("文件加工器，文件加工异常,{}", line, e);
                    throw e;
                }
            }

        } catch (Exception e) {
            log.warn("文件加工器，读取文件内容失败", e);
            throw new CjjClientException(FILE_READ_FAILED_CODE, FILE_READ_FAILED_MSG);
        }
    }

    protected List<String> split(String line, String separator) {
        return Lists.newArrayList(Splitter.on(separator).split(line));
    }

    protected abstract List<String> buildHeads(String line);

    /**
     * 组装数据落表
     *
     * @param context
     * @param fileReadCount
     */
    private Consumer<String> store(FileProcessContext context, AtomicInteger fileReadCount, List<StringBuilder> dataList) {
        return (line -> {
            AbstractFileProcessor abstractFileProcessor = fileProcessors.stream().filter(s -> DbKeyThreadlocalStore.getBankThreadLocal().equals(s.getBank()))
                    .findFirst().orElse(repayPlanFileProcessor);
            StringBuilder sb = abstractFileProcessor.buildBo(context, line);
            if (sb == null) {
                log.warn("标准，数据构建失败,{}", line);
                return;
            }
            fileReadCount.incrementAndGet();
            dataList.add(sb);
        });
    }

    protected abstract StringBuilder buildBo(FileProcessContext context, String line);

    protected boolean ifDone(FundReconciliationSummary summary) {
        return summary != null && RecSummaryStatus.DONE.name().equals(summary.getStatus());
    }

    protected boolean ifIng(FundReconciliationSummary summary) {
        return summary != null && RecSummaryStatus.ING.name().equals(summary.getStatus());
    }

    protected void checkFile(String bucketName, String fileName, FileProcessContext context) {
        if (!s3Service.doesObjectExist(bucketName, fileName)) {
            throw new CjjClientException(FILE_NOT_EXIST_CODE, fileName + FILE_NOT_EXIST_MSG);
        }
    }


    protected abstract String srcFileName(FileProcessContext context);

    protected abstract String dtsFileName(FileProcessContext context);

    protected String getBucket() {
        return defaultBucketName;
    }

    protected abstract String getBank();

}
