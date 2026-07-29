package cn.caijiajia.fundcore.service.pipeline.settlecert;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * 结清证明文件转移
 */
@Slf4j
@Component
public class SettleCertFileTransProcess extends AutoNameProcess<SettleCertGwTransBo> {

    private static final String FILE_PATH = "settleCert/%s/%s.pdf";

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected ProcessResult doProcess(ProcessContext<SettleCertGwTransBo> context, SettleCertGwTransBo bo) {
        if (commonConfigs.getFundcoreSettleFileGwTransBanks().contains(bo.getBank())) {
            StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(bo.getOrderNo());
            HashMap<String, Object> extFields = Maps.newHashMap();
            extFields.put("bizDate", DateUtils.dateToString(DateUtils.addDay(order.getSettleUpAt(), 1), DateStyle.YYYYMMDD));
            extFields.put("lendApplyNo", order.getTransSerial());
            extFields.put("loanReceiptNo", order.getLoanReceiptNo());

            String interfaceId = String.format("d.%s.settle.file", bo.getBank().toLowerCase());
            bo.setInterfaceId(interfaceId);
            FileGwTransferReq req = FileGwTransferReq.builder()
                    .bizSerial(bo.getBizSerial())
                    .interfaceId(interfaceId)
                    .srcPath(bo.getSettleCertResult().getPath())
                    .extField(extFields).build();
            log.info("文件网关请求内容：{}", JSONObject.toJSONString(req));
            FileGwTransferResp response = fileGwTransferAdapter.transfer(req);
            log.info("文件网关返回内容：{}", JSONObject.toJSONString(response));
            if (response != null
                    && response.isAccept()
                    && "2000".equals(response.getCode())) {
                bo.setTargetPath(response.getDstPath());
                return next();
            }
            return pause();
        }


        InputStream inputStream = null;
        try {
            if (BankEnum.SRCBANK.name().equals(bo.getBank())) {
                URL url = new URL(bo.getPath());
                inputStream = url.openStream();
            } else {
                //上海信托接口直接返回字节数组
                inputStream = new ByteArrayInputStream(bo.getSettleCertResult().getByteStream());
            }

            String path = String.format(FILE_PATH, bo.getBank(), bo.getOrderNo());
            s3Service.uploadFile(bucketName, path, inputStream, "pdf");
            context.addFact(DecisionInputConstant.FACT_SETTLE_CERT_CHECK, StatusEnum.SUCCESS);
            bo.setTargetPath(path);
        } catch (Exception ex) {
            log.warn("S3文件上传失败", ex);
            context.addFact(DecisionInputConstant.FACT_SETTLE_CERT_CHECK, StatusEnum.FAIL);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

        }
        return next();
    }

}

