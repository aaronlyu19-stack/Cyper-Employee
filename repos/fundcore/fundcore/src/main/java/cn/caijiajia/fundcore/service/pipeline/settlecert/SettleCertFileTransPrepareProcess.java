package cn.caijiajia.fundcore.service.pipeline.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 结清证明文件传输准备
 */
@Slf4j
@Component
public class SettleCertFileTransPrepareProcess extends AutoNameProcess<SettleCertGwTransBo> {

    //private static final String INTERFACE_ID = "d.settle.cert.%s";

    @Override
    protected ProcessResult doProcess(ProcessContext<SettleCertGwTransBo> context, SettleCertGwTransBo bo) {
//        String interfaceId = String.format(INTERFACE_ID, bo.getBank().toLowerCase());
//        String srcPath = bo.getPath();
//        Map<String, Object> extField = new HashMap<>(16);
//        extField.put("orderNo", bo.getOrderNo());
//        bo.setFileTransSerial(bo.getBizSerial());
//        bo.setExtField(extField);
//        bo.setSrcPath(srcPath);
//        bo.setInterfaceId(interfaceId);
        return next();
    }

}
