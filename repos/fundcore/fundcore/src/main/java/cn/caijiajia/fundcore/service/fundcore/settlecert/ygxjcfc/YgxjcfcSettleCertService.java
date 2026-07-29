package cn.caijiajia.fundcore.service.fundcore.settlecert.ygxjcfc;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.settlecert.SettleCertOperationService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2021-06-03.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YGXJCFC)
public class YgxjcfcSettleCertService implements SettleCertOperationService {

    private static final String DOWNLOAD_SETTLE_FILE = "d.ygxjcfc.settle.file";

    @Autowired
    private SettleCertService settleCertService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FileTransferService fileTransferService;
    @Override
    public void applySettleCert(OrderSettleCertApplyReq req) {
        filterOrderNo(req);
        settleCertService.batchInsertSettleCert(req.getOrderNoList(), req.getBank());
    }

    private void filterOrderNo(OrderSettleCertApplyReq req) {
        //过滤已经申请的
        List<SettleCert> settleCerts = settleCertService.querySettleCertByOrderNOsAndResults(req.getOrderNoList(), Lists.newArrayList(StatusEnum.SUCCESS.name(), StatusEnum.PROCESS.name()));
        List<String> exist = settleCerts.stream().map(SettleCert::getStageOrderNo).collect(Collectors.toList());
        req.getOrderNoList().removeAll(exist);
        if (CollectionUtils.isNotEmpty(req.getOrderNoList())) {
            //过滤出资方结清的订单
            List<String> stageOrders = stageOrderService.queryOrders(req.getOrderNoList()).stream().filter(order -> StageOrderStatus.PAY_OFF.name().equals(order.getFundStatus())).map(StageOrder::getStageOrderNo).collect(Collectors.toList());
            req.setOrderNoList(stageOrders);
        }
    }

    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {

        OrderSettleCertApplyResp orderSettleCertApplyResp = new OrderSettleCertApplyResp();
        orderSettleCertApplyResp.setResult(StatusEnum.PROCESS.name());

        SettleCert settleCert = settleCertService.querySettleCertByOrderNo(req.getOrderNo());

        if (settleCert != null) {

            orderSettleCertApplyResp.setS3Bucket(settleCert.getS3Bucket());

            if (StatusEnum.SUCCESS.name().equals(settleCert.getResult())) {
                orderSettleCertApplyResp.setS3Path(settleCert.getS3Path());
                orderSettleCertApplyResp.setResult(StatusEnum.SUCCESS.name());

            } else {
                String orderNo = req.getOrderNo();
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                FileTransferResultBo fileTransferResultBo = downLoadSettleFileByFilegw(order, settleCert);

                if (fileTransferResultBo != null && StatusEnum.SUCCESS.equals(fileTransferResultBo.getStatus())) {
                    settleCertService.updateSettleCertByFilegw(settleCert.getId(), fileTransferResultBo);
                    orderSettleCertApplyResp.setS3Path(fileTransferResultBo.getDstPath());
                    orderSettleCertApplyResp.setResult(StatusEnum.SUCCESS.name());
                }
            }
        }
        return orderSettleCertApplyResp;
    }

    private FileTransferResultBo downLoadSettleFileByFilegw(StageOrder order, SettleCert settleCert) {
        Map<String, Object> ext = new HashMap<>(2);
        ext.put("transSerial", order.getTransSerial());
        ext.put("execDate", DateUtils.dateToString(settleCert.getApplyTime(), DateStyle.YYYYMMDD));
        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .ext(ext)
                .interfaceId(DOWNLOAD_SETTLE_FILE)
                .build();
        return fileTransferService.executeFileTransfer(node);
    }
}