package cn.caijiajia.fundcore.service.fundcore.settlecert.xmgjbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.settlecert.SettleCertOperationService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author admin
 * @date 2022/04/14 下午13:56
 */

@Slf4j
@Service
@SupportBank(value = BankEnum.XMGJBANK,supportBanks = BankEnum.RIZHAOBANK)
@RequiredArgsConstructor
public class Xmgjbank2RizhaoSettleCertService implements SettleCertOperationService {

    private final StageOrderService stageOrderService;

    private final TransLogService transLogService;
    @Autowired
    private SettleCertService settleCertService;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private S3Service s3Service;

    @Override
    public void applySettleCert(OrderSettleCertApplyReq req) {
        log.info("{}结清证明申请，入参:{}", req.getBank(),JSON.toJSONString(req));
        List<String> orderNoList = req.getOrderNoList();
        orderNoList.add(req.getOrderNo());
        orderNoList = orderNoList.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderNoList)) {
            log.info("{}结清证明申请，订单号为空",req.getBank());
            return;
        }
        List<StageOrder> stageOrders = stageOrderService.queryOrders(orderNoList);
        if (CollectionUtils.isEmpty(stageOrders)) {
            log.info("{}结清证明申请，没有查到订单信息",req.getBank());
            return;
        }
        stageOrders = stageOrders.stream().filter(order -> StageOrderStatus.PAY_OFF.name().equals(order.getFundStatus())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stageOrders)) {
            log.info("{}结清证明申请，没有查到结清的订单，{}", req.getBank(),JSONObject.toJSONString(orderNoList));
            return;
        }
        settleCertService.batchInsertSettleCert(stageOrders.stream().map(StageOrder::getStageOrderNo).collect(Collectors.toList()), req.getBank());

    }

    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        log.info("{}结清证明查询，入参:{}", req.getBank(),JSON.toJSONString(req));

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getOrderNo());
        if (Objects.isNull(stageOrder)) {
            log.info("{}结清证明查询，没有查到订单信息",req.getBank());
            return OrderSettleCertApplyResp.builder().result(StatusEnum.NOT_EXIST.name()).retMsg("订单信息不存在").build();
        }
        SettleCert settleCertExist = settleCertService.querySettleCertByOrderNo(stageOrder.getStageOrderNo());
        if(Objects.isNull(settleCertExist)){
            log.info("{}-querySettleCert结清证明尚未申请",req.getBank(),stageOrder.getStageOrderNo());
            return OrderSettleCertApplyResp.builder().result(StatusEnum.NOT_EXIST.name()).retMsg("结清证明尚未申请").build();
        }

        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append("SettleRecharge_" + req.getBank()).append("/").append(stageOrder.getTransSerial()).append(".pdf");
        if (BankEnum.RIZHAOBANK.name().equals(req.getBank())){
            fileNameBuilder = new StringBuilder().append("SettleRecharge_" + req.getBank()).append("/").append(stageOrder.getLoanReceiptNo()).append(".pdf");
        }
        if (s3Service.doesObjectExist(bucketName, fileNameBuilder.toString())){
            SettleCert settleCert = new SettleCert();
            settleCert.setResult(StatusEnum.SUCCESS.name());
            settleCert.setS3Path(fileNameBuilder.toString());
            settleCertService.updateSettleCertByOrderNo(settleCert, stageOrder.getStageOrderNo());
            return  OrderSettleCertApplyResp.builder().result(StatusEnum.SUCCESS.name()).s3Bucket(bucketName).s3Path(fileNameBuilder.toString()).build();
        }else{
            log.info("{}-querySettleCert结清证明尚未生成",req.getBank(),stageOrder.getStageOrderNo());
        }
        return  OrderSettleCertApplyResp.builder().result(StatusEnum.PROCESS.name()).retMsg("结清证明尚未生成").build();
    }
}
