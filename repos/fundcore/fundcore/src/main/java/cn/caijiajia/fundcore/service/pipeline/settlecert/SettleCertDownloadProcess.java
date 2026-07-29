package cn.caijiajia.fundcore.service.pipeline.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * 结清证明下载
 * @author machi
 */
@Slf4j
@Component
public class SettleCertDownloadProcess extends AutoNameProcess<SettleCertGwTransBo> {

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<SettleCertGwTransBo> processContext, SettleCertGwTransBo bo) {
        log.info("结清证明下载开始，SettleCertGwTransBo = {}",JSONObject.toJSONString(bo));

        HashMap<String, Object> extFields = Maps.newHashMap();
        extFields.put("applyDate", bo.getApplySettleCertDate());
        extFields.put("orderNo",bo.getOrderNo());

        String interfaceId = configs.getLendFileTranserConfig().get(bo.getBank() + "." + "SETTLE_CERT");

        FileGwTransferReq req = FileGwTransferReq.builder()
                .bizSerial(bo.getBizSerial())
                .interfaceId(interfaceId)
                .extField(extFields)
                .build();
        log.info("文件网关请求内容：{}", JSONObject.toJSONString(req));
        FileGwTransferResp response = fileGwTransferAdapter.transfer(req);
        log.info("文件网关返回内容：{}", JSONObject.toJSONString(response));
        if (response != null && response.isAccept() && "2000".equals(response.getCode())) {
            bo.setTargetPath(response.getDstPath());
            return next();
        }
        return pause();
    }
}
