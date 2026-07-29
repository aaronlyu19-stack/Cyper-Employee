package cn.caijiajia.fundcore.service.pipeline.certapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 调用网关转移凭证文件
 *
 * @auth ：majc
 * @date ：2025/3/10
 **/
@Slf4j
@Component
public class FundStandOutTransferCertFileProcess extends AbstractStandCertApplyProcess {

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    /**
     * 约定接口ID 规则
     */
    private static final String INTERFACE_ID = "d.%s.voucher.transfer";

    /**
     * 联合贷接口ID 规则
     */
    private static final String JOINT_LOAN_INTERFACE_ID = "d.jointbank.%s.voucher.transfer";

    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo bo) {
        try {
            if (ifWait(bo)) {
                return pause("FundStandOutTransferCertFileProcess，pause，wait minute");
            }

            String interfaceId = String.format(bo.isJointLoan() ? JOINT_LOAN_INTERFACE_ID : INTERFACE_ID, bo.getBank().toLowerCase());

            //根据bo信息调文件网关进行下载
            FileGwTransferReq compensatoryReq = new FileGwTransferReq();
            Map<String, Object> compensatoryMap = new HashMap();
            compensatoryReq.setBizSerial(UuidUtils.getUuid());
            compensatoryMap.put("lendApplyNo", bo.getStageOrder().getTransSerial());
            compensatoryMap.put("loanReceiptNo", bo.getStageOrder().getLoanReceiptNo());
            compensatoryMap.put("voucherType", bo.getCertTypeEnum().name());
            compensatoryMap.put("voucherApplyDay", DateUtils.dateToString(bo.getExecStartDate(), DateStyle.YYYYMMDD));
            compensatoryMap.put("orderNo", bo.getOrderNo());
            compensatoryMap.put("bizSerial", bo.getBizSerial());
            compensatoryReq.setExtField(compensatoryMap);
            compensatoryReq.setInterfaceId(interfaceId);
            compensatoryReq.setSrcPath(Optional.ofNullable(bo.getCertApplyResult().getPath()).orElse(bo.getTargetPath()));
            FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(compensatoryReq);
            log.info("FundStandOutTransferCertFileProcess,文件转换:{},转换结果:{}", JSONObject.toJSONString(compensatoryReq), JSONObject.toJSONString(fileGwTransferResp));
            if (fileGwTransferResp != null && "2000".equals(fileGwTransferResp.getCode())) {
                bo.getCertApplyResult().setTargetPath(fileGwTransferResp.getDstPath());
                return next();
            }
            return pause();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected boolean checkNode() {
        return true;
    }
}
