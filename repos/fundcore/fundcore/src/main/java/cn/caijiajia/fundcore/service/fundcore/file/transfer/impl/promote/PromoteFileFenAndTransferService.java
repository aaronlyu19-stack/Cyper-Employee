package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.promote;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateStyle;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2020-05-14.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.PROMOTELIMIT)
public class PromoteFileFenAndTransferService extends FileGenAndTransferFlowService {

    // 固定的文件路径，第一个%s为资方名称小写，第二个%s是当前时间
    private static final String PROMOTE_FILE_PATH = "promoteFile/%s/%s_promoteFile";

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        String dateStr = DateFormatUtils.format(execDt, DateStyle.YYYYMMDD.getValue());
        String fileName = String.format(PROMOTE_FILE_PATH, bank.toLowerCase(), dateStr);
//        log.info("下载提额文件请求参数:{},{}",dateStr,fileName);
        String fileContent = s3FileTransferService.downloadString(fileName, Charset.defaultCharset().name());
//        log.info("下载提额文件返回结果:{}",fileContent);
        // 文件不存在抛异常，暂停处理
        if (Strings.isNullOrEmpty(fileContent)) {
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
        return Lists.newArrayList(fileContent);
    }
}
