package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.ygxjcfc;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.AbstractRepayPlanAnalysisService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.Map;

/**
 *
 * 每日下午3点传输
 * Created by huangshimin on 2021-06-03.
 */
@Slf4j
@Service
@SupportBank(BankEnum.YGXJCFC)
public class YgxjcfcRepayPlanAnalysisService extends AbstractRepayPlanAnalysisService {

    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private CommonService commonService;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String fileName, Map<String, Object> exts) {
        StringBuilder fileContent = new StringBuilder();

        String localPath = commonService.getLocalPath(fileName);

        try {
            boolean downloadSuc = downloadFile2Local(fileName, localPath);

            if (!downloadSuc)
                throw new CjjClientException(ErrorResponse.S3_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.S3_DOWNLOAD_FILE_ERR_MSG);

            try (BufferedReader reader = new BufferedReader(new FileReader(localPath))) {
                String fileLine = null;
                while ((fileLine = reader.readLine()) != null) {
                    int indexOf = fileLine.lastIndexOf("|+|");
                    String preFileLine = fileLine.substring(0, indexOf);
                    fileContent.append(preFileLine).append("|+|S|+|").append(fileLine.substring(indexOf)).append(CommonConstant.LINE_SEPERATOR);
                }
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("totalAmt", "");
                jsonObject.put("analysis", fileContent.toString());
                return jsonObject.toJSONString();
            }

        } catch (Exception e) {
            log.warn("{}读取本地文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        } finally {
            commonService.deleteTempFile(localPath);
        }
    }

    /**
     * 从S3下载文件到本地
     *
     * @param filePath
     * @param localPath
     * @return
     */
    private boolean downloadFile2Local(String filePath, String localPath) {
        try (InputStream in = s3Service.downloadFile(bucketName, filePath); OutputStream out = new FileOutputStream(localPath)) {
            IOUtils.copy(in, out);
            return true;
        } catch (Exception e) {
            log.warn("{}下载还款计划文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
        }
        return false;
    }

}
