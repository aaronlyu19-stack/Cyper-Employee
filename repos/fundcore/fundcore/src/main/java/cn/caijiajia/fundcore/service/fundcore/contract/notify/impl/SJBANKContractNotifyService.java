package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.SequenceUtil;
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
 * 盛京银行文件传输
 *
 * @author huchen
 * @date 2024/12/30
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SJBANK)
public class SJBANKContractNotifyService implements IContractNotifyService {

    @Autowired
    private OssService ossS3Service;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    private static final String KEY_WORD = "fileList";
    private static final String LINE = "_";
    private static final String POINT = ".";
    private static final String DIS_PATH = "SJBANK/temp/";

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        JSONObject data = new JSONObject();
        contractNames.forEach(contractName -> {
            if (contractName.contains(LINE)) {
                String substring = contractName.substring(contractName.lastIndexOf(LINE) + 1, contractName.lastIndexOf(POINT));
                String fileName = DIS_PATH + contractName;
                try (InputStream inputStream = ossS3Service.downloadFile(bucketName, fileName)) {
                    byte[] bytes = IoUtil.readBytes(inputStream);
                    data.put(substring, Base64.encode(bytes));
                } catch (Exception e) {
                    log.warn("文件上传异常,异常信息：【{}】", e.getMessage());
                }
            }
        });
        JSONObject dataJson = lendTransBo.getDataJson();
        dataJson.put("fileTransferApplyNo", sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.FILE_TRANSFER));
        dataJson.put(KEY_WORD, data);
        lendTransBo.setDataJson(dataJson);
        ContractNotifyResult notifyResult;
        notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CONTRACT_NOTIFY,
                JSON.toJSONString(lendTransBo), ContractNotifyResult.class);
        return notifyResult;
    }

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {
        return null;
    }

    @Override
    public ContractNotifyResult notifyQuery(LendTransBo lendTransBo) {
        ContractNotifyResult contractNotifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CONTRACT_NOTIFY_QUERY,
                JSON.toJSONString(lendTransBo), ContractNotifyResult.class);
        if (StatusEnum.SUCCESS.equals(contractNotifyResult.getStatus())) {
            List<String> contractNames = lendTransBo.getContractNames();
            contractNames.forEach(contractName -> {
                if (contractName.contains(LINE)) {
                    try {
                        String fileName = DIS_PATH + contractName;
                        ossS3Service.delete(bucketName, fileName);
                    } catch (Exception e) {
                        log.error("文件删除异常, 异常信息：【{}】", e.getMessage());
                    }
                }
            });
            // 成功后移除
            lendTransBo.getDataJson().remove(KEY_WORD);
        }
        return contractNotifyResult;
    }

    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo lendTransBo) {
        return null;
    }
}
