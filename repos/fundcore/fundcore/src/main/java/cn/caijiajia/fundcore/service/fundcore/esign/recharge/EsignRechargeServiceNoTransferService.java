package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * 协议回灌，不执行文件传输
 *
 * @Author wangjingyuan
 * @Date 2020/6/8 6:08 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class EsignRechargeServiceNoTransferService extends AbstractEsignRechargeService {

    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private ContractSignLogService contractSignLogService;

    /**
     * 判断文件是否已存在于S3
     *
     * @param bankEsignInfo
     * @param bank
     * @param order
     * @param execDate
     * @return
     */
    @Override
    protected FileTransferResultBo transfer(EsignConfig.BankEsignInfo bankEsignInfo, String bank, StageOrder order, Date execDate) {
        String templateCode = bankEsignInfo.getTemplateCode();
        String orderNo = order.getStageOrderNo();
        List<ContractSignLog> contractSignLogs = contractSignLogService.selectByStageOrderNoAndTemplateCode(orderNo, templateCode);
        if (CollectionUtils.isEmpty(contractSignLogs)
                || !s3FileTransferService.isFileExist(contractSignLogs.get(0).getContractPath())) {
            log.warn("订单{}的{}协议在S3上不存在", orderNo, templateCode);
            return null;
        }
        log.info("订单：{},回灌从s3下载成功，path:{}",order,contractSignLogs.get(0).getContractPath());
        return FileTransferResultBo.builder().dstPath(contractSignLogs.get(0).getContractPath()).build();
    }
}
