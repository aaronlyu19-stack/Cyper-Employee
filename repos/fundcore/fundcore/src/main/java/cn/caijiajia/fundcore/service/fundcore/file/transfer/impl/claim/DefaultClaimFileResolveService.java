package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.claim;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.file.parser.FileParserFactory;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 这边是亿联用的默认的
 *
 * Created by huangshimin on 2022-07-04.
 */
@Slf4j
@Service
public class DefaultClaimFileResolveService implements IClaimFileResolveService {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private CommonService commonService;
    @Resource
    private FileParserFactory fileParserFactory;

    private List<String> parseBatchFile(String fileStr, String bank) {
        return fileParserFactory.doParseFile(bank, fileStr);//未用代理模式
    }

    @Override
    public List<String> getClaimFilePlan(String bank, Date execDt) {
        List<String> files = new ArrayList<>();
        try {
            String path = "Reconciliation_" + bank + "/claim/" + new DateTime(execDt).withTimeAtStartOfDay().toString("yyyyMMdd");
            log.info("回购文件路径" + path);
            String fileStr = commonService.findFileStr(path);
            files = parseBatchFile(fileStr, bank);
        } catch (Exception e) {
            log.info("解析回购文件文件失败", e);
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }
        return files;
    }
}
