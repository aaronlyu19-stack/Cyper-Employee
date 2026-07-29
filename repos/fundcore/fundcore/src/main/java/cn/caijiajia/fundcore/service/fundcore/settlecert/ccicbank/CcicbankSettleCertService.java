package cn.caijiajia.fundcore.service.fundcore.settlecert.ccicbank;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.settlecert.SettleCertOperationService;
import cn.caijiajia.fundcore.service.fundcore.settlecert.SettleCertServiceFactory;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 结清证明服务类
 *
 * @author 胡彪
 * @date 2020-10-13
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.CCICBANK, supportBanks = {BankEnum.DYCCB})
public class CcicbankSettleCertService implements SettleCertOperationService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private SettleCertService settleCertService;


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
        if (CollectionUtils.isNotEmpty(req.getOrderNoList())) {
            initSettleCert(req);
        }
    }

    /**
     * 结清证明查询
     *
     * @param req 请求
     * @return obj
     */
    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        SettleCert settleCert = settleCertService.querySettleCertByOrderNo(req.getOrderNo());
        if (settleCert != null) {
            return OrderSettleCertApplyResp.builder().result(settleCert.getResult()).s3Bucket(settleCert.getS3Bucket()).s3Path(settleCert.getS3Path()).build();
        }
        return OrderSettleCertApplyResp.builder().result(StatusEnum.PROCESS.name()).build();
    }

    private void filterOrderNo(OrderSettleCertApplyReq req) {
        //过滤已经申请的
        List<SettleCert> settleCerts = settleCertService.querySettleCertByOrderNOsAndResults(req.getOrderNoList(), Lists.newArrayList("SUCCESS", "PROCESS"));
        List<String> exist = settleCerts.stream().map(SettleCert::getStageOrderNo).collect(Collectors.toList());
        req.getOrderNoList().removeAll(exist);
        if (CollectionUtils.isNotEmpty(req.getOrderNoList())) {
            //过滤出资方结清的订单
            List<String> stageOrders = stageOrderService.queryOrders(req.getOrderNoList()).stream().filter(order -> StageOrderStatus.PAY_OFF.name().equals(order.getFundStatus())).map(StageOrder::getStageOrderNo).collect(Collectors.toList());
            req.setOrderNoList(stageOrders);
        }
    }

    /**
     * 初始化结清证明表
     *
     * @param req req
     */
    public void initSettleCert(OrderSettleCertApplyReq req) {
        Date now = new Date();
        req.getOrderNoList().stream().forEach(str -> {
            SettleCert settleCert = new SettleCert();
            settleCert.setStageOrderNo(str);
            settleCert.setFund(req.getBank());
            settleCert.setApplyTime(now);
            settleCert.setCreatedAt(now);
            settleCert.setResult("PROCESS");
            settleCertService.insertSelective(settleCert);
        });

    }
}
