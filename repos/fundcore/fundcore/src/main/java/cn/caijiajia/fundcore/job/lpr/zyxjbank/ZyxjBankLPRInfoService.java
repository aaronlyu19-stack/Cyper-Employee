package cn.caijiajia.fundcore.job.lpr.zyxjbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Date;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ZyxjBankLPRInfoService {
    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    public void executeJob(String typeLpr, Date date) {
        String bank=DbKeyThreadlocalStore.getBankThreadLocal();
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.valueOf(bank).name());
        // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(typeLpr).append("/");
        fileNameBuilder.append(new DateTime(date).toString("yyyyMMdd"));
        // S3对账文件路径
        String fileName = fileNameBuilder.toString();
        try {
            if (s3Service.doesObjectExist(bucketName, fileName)) {
                handleLprFile(findFileStr(fileName));
            } else {
                log.warn("ZyxjBankLPRInfoService-LPR解析失败,文件不存在!,{}", fileName);
                throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
            }
        } catch (Exception e){
            log.warn("ZyxjBankLPRInfoService-LPR解析异常!,{}", fileName);
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    /**
     * 下载
     * @param resultPath
     * @return
     * @throws IOException
     */
    public String findFileStr(String resultPath) throws IOException {
        log.info("当前oss路径：{}",resultPath);
        try (InputStream in = s3Service.downloadFile(bucketName, resultPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(CommonConstant.LINE_SEPERATOR);
            }
            return sb.toString();
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
        }
    }

    /**
     * lpr解析
     * @param fileStr
     */
    private void handleLprFile(String fileStr) {
        if (StringUtils.isBlank(fileStr)) {
            return;
        }
        LprQueryResult lprQueryResult = new LprQueryResult();
        try (Scanner scanner = new Scanner(fileStr)) {
            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();
                if (!Strings.isNullOrEmpty(file)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        lineCount++;
                        continue;
                    }
                    JSONObject fileInfo = JSONObject.parseObject(file);
                    if ("01".equals(fileInfo.getString("lpr_rate_type"))) {
                        lprQueryResult.setBaseRate(fileInfo.getString("lpr_issue_maprice"));
                        lprQueryResult.setPublishDate(fileInfo.getString("lpr_maprice_issue_dt"));
                    }
                }
            }
            // 更新redis中lpr信息
            String lprKey = String.join(":", "fundcore", "lprInfo", BankEnum.ZYXJBANK.name());
            redisClient.getRedisOps().opsForValue().set(lprKey, JSONObject.toJSONString(lprQueryResult), 365, TimeUnit.DAYS);
        } catch (Exception e) {
            log.warn("lpr文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
