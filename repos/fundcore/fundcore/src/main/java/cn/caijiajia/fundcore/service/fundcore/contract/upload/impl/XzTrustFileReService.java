package cn.caijiajia.fundcore.service.fundcore.contract.upload.impl;

import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.util.*;

/**
 * 西藏信托-文件重传
 */
@Slf4j
@Service
public class XzTrustFileReService {

    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BfFlowService bfFlowService;

    //文件重新生成上传
    public void reFileUpLoad() {
        log.info("文件重传开始：{}",DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD));
        Map<String, Object> xzxtBankMap = configs.getBankProperties().get(BankEnum.XZTRUST.toString());
        log.info("文件重新生成上传xzxtBankMap:{}", JSONObject.toJSONString(xzxtBankMap));
        String filePath = xzxtBankMap.get("s3FilePath").toString();
        String fileStr = getFileStr(filePath);
        log.info("文件重新生成上传fileStr:{}", fileStr);
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                execReFile(scanner.nextLine());
            }
        } catch (Exception e) {
            log.warn("文件重传失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    private void execReFile(String data) {
        if (StringUtils.isNotBlank(data)) {
            JSONObject dataJson = JSONObject.parseObject(data);
            Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
            String needBizFlow = lendSuccessGenContractMap.get(BankEnum.XZTRUST.name());
            LendTransBo lendTransBo = getLendTransBo(dataJson, needBizFlow);
            //获取业务流key-fundcore_aibank_upload_image_credit_esign
            Map<String, Object> xzxtBankMap = configs.getBankProperties().get(BankEnum.XZTRUST.toString());
            String bizFlowKey = xzxtBankMap.get("esignBizFlowKey").toString();
            if (lendTransBo != null) {
                String bizSerial = UUID.randomUUID().toString();
                bizFlowFactory.createBizFlow(bizFlowKey, bizSerial, Maps.newHashMap(), lendTransBo);
            }
        }
    }

    private LendTransBo getLendTransBo(JSONObject dataJson, String needBizFlow) {
        String loanNo = dataJson.getString("loanNo");
        String feeRate = dataJson.getString("feeRate");
        Map<String, Object> xzxtBankMap = configs.getBankProperties().get(BankEnum.XZTRUST.toString());
        List<String> eSignInterfaceIds = (List<String>) xzxtBankMap.get("eSignInterfaceIds");
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        if (stageOrder != null) {
            String bizSerial = stageOrder.getStageOrderNo() + "_" + needBizFlow;
            List<BfProcessInfo> bfProcessInfoList = bfFlowService.queryBfProcessBySerialAndProcessBeanName(bizSerial, "esignEntranceProcess");
            if (!CollectionUtils.isEmpty(bfProcessInfoList)) {
                BfProcessInfo bfProcessInfo = bfProcessInfoList.get(0);
                if (bfProcessInfo.getParam() != null && bfProcessInfo.getParam().contains("LendTransBo")) {
                    String param = String.valueOf(JSONObject.parseObject(bfProcessInfo.getParam()).get("value"));
                    LendTransBo lendTransBo = JSONObject.parseObject(param, LendTransBo.class);
                    if (lendTransBo != null) {
                        lendTransBo.setESignInterfaceIds(eSignInterfaceIds);
                        lendTransBo.getDataJson().put("feeRate", feeRate);
                        lendTransBo.getDataJson().put("esignType", "reFile");
                    }
                    return lendTransBo;
                }
            }
        }
        return null;
    }

    private String getFileStr(String filePath) {
        return s3FileTransferService.downloadString(filePath, Charset.defaultCharset().name());
    }
}
