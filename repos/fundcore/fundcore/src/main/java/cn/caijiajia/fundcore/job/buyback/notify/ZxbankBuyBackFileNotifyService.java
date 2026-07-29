package cn.caijiajia.fundcore.job.buyback.notify;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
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
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ZxbankBuyBackFileNotifyService {
    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    public void executeJob(String fileType, Date date) {
        String bank=DbKeyThreadlocalStore.getBankThreadLocal();
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.valueOf(bank).name());
        String dateStr = DateUtils.dateToString(date, DateStyle.YYYYMMDD);
        // 约定下载路径为：Reconciliation_资方名称/对账类型/日期/文件名
        String fileName =String.format("%s_%s_%s", bank.toLowerCase(),fileType, dateStr);
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(fileType).append("/").append(dateStr).append("/");
        fileNameBuilder.append(fileName).append(".txt");
        // S3对账文件路径
        String filePath = fileNameBuilder.toString();
        try {
            if (s3Service.doesObjectExist(bucketName, filePath)) {
                handleBuyBackFile(findFileStr(bank,fileType,dateStr,fileName),fileName);
            } else {
                log.warn("ZxbankBuyBackFileNotifyService文件不存在!,{}", filePath);
            }
        } catch (Exception e){
            log.warn("ZxbankBuyBackFileNotifyService文件不存在!,{}", filePath);
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    /**
     * 下载
     * @param resultPath
     * @return
     */
    public String findFileStr(String bank,String fileType,String date,String resultPath) throws IOException {
        String str ="/upload/nls/assets/";
//                "HBA/012037001/from/eday/DH0003/${CURR_DATE#DATE:yyyyMMdd}/${#RE:.*}
        StringBuilder filePath = new StringBuilder();
        filePath.append(str).append(BankEnum.ZXBANK.name().equals(bank) ? "HBA" :"HBB").append("/")
                .append(BankEnum.ZXBANK.name().equals(bank) ? "012037001" : "012036001").append("/")
                .append("from").append("/").append("eday").append("/")
                .append(ReconciliationConstant.BUY_BACK.equals(fileType) ? "DH0003" :"DH0002").append("/")
                .append(date).append("/").append(resultPath).append(".txt");
        log.info("dstpath路径：{}",filePath);
        return filePath.toString();
    }

    /**
     * lpr解析
     * @param fileStr
     */
    private void handleBuyBackFile(String fileStr,String seqNo) {

        if (StringUtils.isBlank(fileStr)) {
            return;
        }
        log.info("handleBuyBackFile振兴回购文件通知，文件:{}", fileStr);
        JSONObject dataJson = new JSONObject();
        dataJson.put("applyNo", seqNo);
        dataJson.put("contractNames", seqNo+".txt");
        dataJson.put("transType", "5");
        dataJson.put("dstPath", fileStr);
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(DbKeyThreadlocalStore.getBankThreadLocal(), TransCodeEnum.UPLOAD_FILE,
                JSONObject.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("合同通知返回为空");
            // 合同通知类接口应该为可重试接口，故设置为fail
            throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }
    }
}
