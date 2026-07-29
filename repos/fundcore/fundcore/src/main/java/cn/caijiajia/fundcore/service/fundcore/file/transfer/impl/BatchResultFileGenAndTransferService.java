package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * 中信批扣结果文件
 * Created by huangshimin on 2019-07-03.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.BATCHRESULTFILE)
public class BatchResultFileGenAndTransferService extends FileGenAndTransferFlowService {

    private static final String D_BATCH_FILE = "d.citiccfc.batch.file";

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private CommonService commonService;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        List<String> files = new ArrayList<>();
        try {
            String dateStr = fileTransferConfigs.getCiticcfcAfreshDate().get(D_BATCH_FILE);
            String nowDate = StringUtils.isNotBlank(dateStr) ? dateStr : DateUtils.dateToString(new Date(), "yyyyMMdd");
            String path = "citiccfc/repay/" + nowDate + "/LM_ATPY_DETAL_" + nowDate + ".txt";

            String fileStr = commonService.findFileStr(path);
            files = parseBatchFile(fileStr);
        } catch (Exception e) {
            log.info("解析中信文件文件失败", e);
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }
        return files;
    }

    private List<String> parseBatchFile(String fileStr) {
        Scanner in = null;

        try {
            List<String> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                String[] dataStr = str.split("\\|");
                JSONObject batchFile = new JSONObject();
                batchFile.put("payNo", dataStr[0]);
                batchFile.put("serialNo", dataStr[1]);
                batchFile.put("loanNo", dataStr[2]);
                batchFile.put("stageNo", dataStr[3]);
                batchFile.put("repayDate", dataStr[4]);
                batchFile.put("repayAmt", dataStr[5]);
                list.add(JSONObject.toJSONString(batchFile));
            }
            return list;
        } catch (Exception e) {
            log.warn("批扣文件解析失败:", e);
            throw new cn.caijiajia.framework.exceptions.CjjServerException(ErrorResponse.FILE_ERR_CODE,
                    ErrorResponse.FILE_ERR_MSG);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }
}
