package cn.caijiajia.fundcore.service.fundcore.settlecert.xianBank;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 西安银行结清证明申请
 *
 * @author wuhw
 * @date 2021-09-27
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XIANBANK)
public class XianBankSettleCertService implements SettleCertOperationService {

    private static final String DOWNLOAD_SETTLE_FILE = "d.xianbank.querySettle.file";

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SettleCertService settleCertService;
    @Autowired
    private FileTransferService fileTransferService;

    /**
     * 结清证明申请
     *
     * @param req 请求
     * @return obj
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applySettleCert(OrderSettleCertApplyReq req) {
        filterOrderNo(req);
        settleCertService.batchInsertSettleCert(req.getOrderNoList(), req.getBank());
    }


    /**
     * 结清证明查询
     *
     * @param req 请求
     * @return obj
     */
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
                FileTransferResultBo fileTransferResultBo = downLoadSettleFileByFilegw(order);
                if (fileTransferResultBo != null && StatusEnum.SUCCESS.equals(fileTransferResultBo.getStatus())) {
                    settleCertService.updateSettleCertByFilegw(settleCert.getId(), fileTransferResultBo);
                    orderSettleCertApplyResp.setS3Path(fileTransferResultBo.getDstPath());
                    orderSettleCertApplyResp.setResult(StatusEnum.SUCCESS.name());
                }
            }
        }
        return orderSettleCertApplyResp;
    }

    /**
     * 通过文件网关下载文件
     * @param order
     * @return
     */
    private FileTransferResultBo downLoadSettleFileByFilegw(StageOrder order) {
        Map<String, Object> extFields = new HashMap<>(2);
        extFields.put("settleDate", DateUtils.dateToString(order.getFundRepayTime(), DateStyle.YYYYMMDD));
        //资方借据号
        extFields.put("loanReceiptNo",order.getLoanReceiptNo());
        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .ext(extFields)
                .interfaceId(DOWNLOAD_SETTLE_FILE)
                .build();
        return fileTransferService.executeFileTransfer(node);
    }


    private void filterOrderNo(OrderSettleCertApplyReq req) {
        //过滤已经申请的
        List<SettleCert> settleCerts = settleCertService.querySettleCertByOrderNOsAndResults(req.getOrderNoList(), Lists.newArrayList("SUCCESS", "PROCESS"));
        List<String> exist = settleCerts.stream().map(SettleCert::getStageOrderNo).collect(Collectors.toList());
        req.getOrderNoList().removeAll(exist);

        //过滤出资方结清的订单
        if (CollectionUtils.isEmpty(req.getOrderNoList())) {
            return;
        }
        List<String> stageOrders = stageOrderService.queryOrders(req.getOrderNoList()).stream().filter(order -> StageOrderStatus.PAY_OFF.name().equals(order.getFundStatus())).map(StageOrder::getStageOrderNo).collect(Collectors.toList());
        if (stageOrders.size() != req.getOrderNoList().size()) {
            throw new CjjServerException(1001, "存在资方未结清的订单");
        }
        req.setOrderNoList(stageOrders);

    }
}
