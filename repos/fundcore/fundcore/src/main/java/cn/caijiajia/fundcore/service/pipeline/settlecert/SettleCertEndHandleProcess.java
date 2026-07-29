package cn.caijiajia.fundcore.service.pipeline.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 结清证明
 */
@Slf4j
@Component
public class SettleCertEndHandleProcess extends AutoNameProcess<SettleCertGwTransBo> {

    @Autowired
    private DockingProducer dockingProducer;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private SettleCertService settleCertService;

    @Override
    protected ProcessResult doProcess(ProcessContext<SettleCertGwTransBo> context, SettleCertGwTransBo bo) {

        SettleCert settleCert = new SettleCert();
        settleCert.setResult(StatusEnum.SUCCESS.name());
        settleCert.setS3Bucket(bucketName);
        settleCert.setS3Path(bo.getTargetPath());
        settleCertService.updateSettleCertByOrderNo(settleCert, bo.getOrderNo());
        //消息通知
        sendMsg(bo);
        return next();
    }


    private void sendMsg(SettleCertGwTransBo bo) {
        Map<String, String> msg = new HashMap<>();
        msg.put("bank", bo.getBank());
        msg.put("orderNo", bo.getOrderNo());
        msg.put("s3Path", bo.getTargetPath());
        msg.put("s3Bucket", bucketName);
        dockingProducer.sendSettleCertSuccessMsg(msg);
    }
}
