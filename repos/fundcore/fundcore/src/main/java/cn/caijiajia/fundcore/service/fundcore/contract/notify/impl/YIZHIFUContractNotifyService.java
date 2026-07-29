package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;


/**
 * 翼支付影像件上传
 * 从S3获取文件流，循环调用资方影像上传接口
 *
 * @author huchen
 * @date 2026/04/14
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YIZHIFU)
public class YIZHIFUContractNotifyService implements IContractNotifyService {

    @Autowired
    private OssService ossS3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    private static final String LINE = "_";
    private static final String POINT = ".";
    private static final String DIS_PATH = "YIZHIFU/temp/";
    private static final String BASE64_SUFFIX = "Base64";

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        JSONObject dataJson = lendTransBo.getDataJson();
        if (dataJson == null) {
            dataJson = new JSONObject();
            lendTransBo.setDataJson(dataJson);
        }
        for (String contractName : contractNames) {
            if (contractName.contains(LINE)) {
                String imageKey = contractName.substring(contractName.lastIndexOf(LINE) + 1, contractName.lastIndexOf(POINT));
                String base64Key = imageKey + BASE64_SUFFIX;
                String fileName = DIS_PATH + contractName;
                try (InputStream inputStream = ossS3Service.downloadFile(bucketName, fileName)) {
                    byte[] bytes = IoUtil.readBytes(inputStream);
                    // 用带Base64后缀的key存放文件流，避免与原始key冲突
                    dataJson.put(base64Key, Base64.encode(bytes));
                    String reqJson = JSON.toJSONString(lendTransBo);
                    log.info("翼支付影像上传请求报文, contractName={}, lendProcess.creditAccessResult={}, creditAccessResult={}",
                            contractName,
                            lendTransBo.getLendProcess() != null ? JSON.toJSONString(lendTransBo.getLendProcess().getCreditAccessResult()) : "lendProcess为null",
                            JSON.toJSONString(lendTransBo.getCreditAccessResult()));
                    ContractNotifyResult result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CONTRACT_NOTIFY,
                            reqJson, ContractNotifyResult.class);
                    if (result == null) {
                        dataJson.remove(base64Key);
                        log.warn("翼支付影像上传资方接口返回 null, contractName={}, fundgw 超时或脚本异常", contractName);
                        return ContractNotifyResult.builder().status(StatusEnum.FAIL).retMsg("翼支付影像上传资方返回为空").build();
                    }
                    if (!StatusEnum.SUCCESS.equals(result.getStatus())) {
                        dataJson.remove(base64Key);
                        return result;
                    }
                    dataJson.remove(base64Key);
                } catch (Exception e) {
                    dataJson.remove(base64Key);
                    log.warn("翼支付文件上传异常, contractName={}, 异常信息：【{}】", contractName, e.getMessage());
                    return ContractNotifyResult.builder().status(StatusEnum.FAIL).retMsg(e.getMessage()).build();
                }
            }
        }
        return ContractNotifyResult.builder().status(StatusEnum.SUCCESS).build();
    }

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {
        return null;
    }

    @Override
    public ContractNotifyResult notifyQuery(LendTransBo lendTransBo) {
        return null;
    }

    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo lendTransBo) {
        return null;
    }
}
