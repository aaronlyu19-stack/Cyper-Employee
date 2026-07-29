package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PsbcxjCollectionFileBuilderService implements ICollectionFileBuilderService {

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Autowired
    private ContractLogService contractLogService;

    @Override
    public List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam) {
        if (lendTransBo.getBizSupport() == BizSupportEnum.CREDIT) {
            return buildCreditFile(lendTransBo);
        } else {
            return buildLendFile(lendTransBo, extraParam);
        }
    }

    public List<SubFileTransferReq> buildCreditFile(LendTransBo lendTransBo) {
        List<SubFileTransferReq> subFileTransferList = new ArrayList<>();
        ImageInfoResp imageInfoResp = obtainImageInfoService.getImageInfo(lendTransBo.getLendForm().getUid());
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        // 加入影像
        subFileTransferList.add(buildSubFileTransferReq(imageInfoResp.getBucketName(), creditApplyNo + "_IDCardFront.png", imageInfoResp.getIdCardBo().getIdCardFont()));
        subFileTransferList.add(buildSubFileTransferReq(imageInfoResp.getBucketName(), creditApplyNo + "_IDCardBackward.png", imageInfoResp.getIdCardBo().getIdCardBack()));
        // 身份证更新不需要带入合同
        if (lendTransBo.getDataJson() != null && lendTransBo.getDataJson().getBoolean("PsbcxjIdCardModify") != null && lendTransBo.getDataJson().getBoolean("PsbcxjIdCardModify")) {
            return subFileTransferList;
        }
        subFileTransferList.add(buildSubFileTransferReq(imageInfoResp.getBucketName(), creditApplyNo + "_FacePhoto.png", imageInfoResp.getLivePhotos().get(0)));
        // 加入知情确认书
        List<ContractLog> contractLogs = contractLogService.queryContractLogByOrderNo(lendTransBo.getLendForm().getUid());
        contractLogs.forEach(contractLog -> {
            if (contractLog.getContractName().equals("zyxj_grxfdkht")) {
                subFileTransferList.add(buildSubFileTransferReq(contractLog.getS3Bucket(), creditApplyNo + "_AfterCredit_LoanContract.pdf", contractLog.getS3Path()));
            } else if (contractLog.getContractName().equals("zyxj_khzqqrs")) {
                subFileTransferList.add(buildSubFileTransferReq(contractLog.getS3Bucket(), creditApplyNo + "_Authority.pdf", contractLog.getS3Path()));
            }
        });
        return subFileTransferList;
    }

    public List<SubFileTransferReq> buildLendFile(LendTransBo lendTransBo, JSONObject extraParam) {
        // 加入其他借款相关协议
        List<SubFileTransferReq> subFileTransferList = new ArrayList<>();
        lendTransBo.getDataJson().putAll(extraParam);
        CreditInfo creditInfo = JSONObject.parseObject(JSONObject.toJSONString(lendTransBo.getDataJson().get("creditInfo")), CreditInfo.class);
        List<ContractLog> contractLogs = contractLogService.queryContractLogByOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        contractLogs.forEach(contractLog -> {
            if (contractLog.getContractName().equals("zyxj_dkqrs")) {
                subFileTransferList.add(buildSubFileTransferReq(contractLog.getS3Bucket(), creditInfo.getRsv1() + "_AfterLoan_Contract.pdf", contractLog.getS3Path()));
            }
        });
        return subFileTransferList;
    }

    public SubFileTransferReq buildSubFileTransferReq(String bucketName, String dstFileName, String srcFileId) {
        SubFileTransferReq subFileTransferReq = new SubFileTransferReq();
        subFileTransferReq.setS3Bucket(bucketName);
        subFileTransferReq.setDstFileName(dstFileName);
        subFileTransferReq.setSrcFileId(srcFileId);
        return subFileTransferReq;
    }

    @Override
    public Map<String, Object> getFileName(LendTransBo lendTransBo, JSONObject jsonObject) {
        String loanName;
        String applyNo;
        String serialNo;
        if (lendTransBo.getBizSupport() == BizSupportEnum.CREDIT) {
            loanName = "CreditMaterial";
            applyNo = lendTransBo.getLendProcess().getCreditApplyNo();
            serialNo = lendTransBo.getLendProcess().getCreditApplyNo();
        } else {
            CreditInfo creditInfo = JSONObject.parseObject(JSONObject.toJSONString(lendTransBo.getDataJson().get("creditInfo")), CreditInfo.class);
            loanName = "LoanMaterial";
            applyNo = creditInfo.getRsv1();
            serialNo = lendTransBo.getLendProcess().getApplyNo();
        }
        String fileName = String.format(jsonObject.getString("fileName"), loanName, applyNo);
        Map<String, Object> extMap = new HashMap<>();
        extMap.put("fileName", fileName);
        extMap.put("serialNo", serialNo);
        return extMap;
    }
}
