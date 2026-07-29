package cn.caijiajia.fundcore.service.fundcore.settlecert;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.APPLY_DATE;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.ORDER_NO;

/**
 * 国投结清证明
 *
 * @author liuchenglong
 * @date 2022/04/24/15:29
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SDICTKTRUST)
public class SdictktrustSettleCertServiceImpl extends DefaultSettleCertService implements SettleCertOperationService {

    private static final String DOWNLOAD_SETTLE_FILE = "d.sdictktrust.settle.file";

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FileTransferService fileTransferService;

    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {

        OrderSettleCertApplyResp orderSettleCertApplyResp = new OrderSettleCertApplyResp();
        orderSettleCertApplyResp.setResult(StatusEnum.PROCESS.name());

        SettleCert settleCert = settleCertService.querySettleCertByOrderNo(req.getOrderNo());

        if (Objects.isNull(settleCert)) {
            return orderSettleCertApplyResp;
        }

        orderSettleCertApplyResp.setS3Bucket(settleCert.getS3Bucket());
        if (StatusEnum.SUCCESS.name().equals(settleCert.getResult())) {
            orderSettleCertApplyResp.setS3Path(settleCert.getS3Path());
            orderSettleCertApplyResp.setResult(StatusEnum.SUCCESS.name());
            return orderSettleCertApplyResp;
        }
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(req.getOrderNo());
        FileTransferResultBo fileTransferResultBo = downLoadSettleFileByFilegw(order, settleCert);
        if (fileTransferResultBo != null && StatusEnum.SUCCESS.equals(fileTransferResultBo.getStatus())) {
            settleCertService.updateSettleCertByFilegw(settleCert.getId(), fileTransferResultBo);
            orderSettleCertApplyResp.setS3Path(fileTransferResultBo.getDstPath());
            orderSettleCertApplyResp.setResult(StatusEnum.SUCCESS.name());
        }
        return orderSettleCertApplyResp;
    }

    private FileTransferResultBo downLoadSettleFileByFilegw(StageOrder order, SettleCert settleCert) {
        Map<String, Object> extFields = new HashMap<>(4);
        extFields.put(APPLY_DATE, DateUtils.dateToString(settleCert.getApplyTime(), DateStyle.YYYYMMDD));
        //资方借据号
        extFields.put(ORDER_NO, order.getStageOrderNo());
        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .ext(extFields)
                .interfaceId(DOWNLOAD_SETTLE_FILE)
                .build();
        return fileTransferService.executeFileTransfer(node);
    }
}
