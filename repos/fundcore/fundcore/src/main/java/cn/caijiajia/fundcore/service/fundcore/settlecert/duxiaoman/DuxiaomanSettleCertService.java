package cn.caijiajia.fundcore.service.fundcore.settlecert.duxiaoman;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertResult;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.settlecert.SettleCertOperationService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuchenglong
 * @date 2021/10/09 上午10:56
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.DUXIAOMAN)
@RequiredArgsConstructor
public class DuxiaomanSettleCertService implements SettleCertOperationService {

    private final StageOrderMapper stageOrderMapper;
    private final CreditInfoService creditInfoService;

    private final FundGatewayAdaptor fundGatewayAdaptor;
    private final TransLogService transLogService;

    @Override
    public void applySettleCert(OrderSettleCertApplyReq req) {
        log.info("度小满结清证明申请，入参:{}", JSON.toJSONString(req));
        List<String> orderNoList = req.getOrderNoList();
        orderNoList.add(req.getOrderNo());
        orderNoList = orderNoList.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderNoList)) {
            log.info("度小满结清证明申请，订单号为空");
            return;
        }
        List<StageOrder> stageOrders = getStageOrderByOrderNo(orderNoList);
        if (CollectionUtils.isEmpty(stageOrders)) {
            log.info("度小满结清证明申请，没有查到订单信息");
            return;
        }
        List<String> loanReceiptNos = stageOrders.stream()
                .filter(v -> StringUtils.isNotBlank(v.getLoanReceiptNo()))
                .map(StageOrder::getLoanReceiptNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(loanReceiptNos)) {
            log.info("度小满结清证明申请，没有查到订单对应借据号");
            return;
        }
        StageOrder order = stageOrders.get(0);
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());
        if (Objects.isNull(creditInfo) || StringUtils.isBlank(creditInfo.getCertNo())) {
            log.info("度小满结清证明申请，没有查到客户对应所需授信信息");
            return;
        }
        String certNo = creditInfo.getCertNo();
        Map<String, Object> requestMap = new HashMap<>(3);
        requestMap.put("loanReceiptNos", loanReceiptNos);
        requestMap.put("certNo", certNo);
        requestMap.put("settleEmail", req.getEmail());
        SettleCertResult result = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.SETTLE_CERT_NOTIFY_FUND,
                JSON.toJSONString(requestMap), SettleCertResult.class);
        insertTransLog(result, stageOrders);

    }

    private List<StageOrder> getStageOrderByOrderNo(List<String> orderNoList) {
        if (CollectionUtils.isEmpty(orderNoList)) {
            return Collections.emptyList();
        }
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andStageOrderNoIn(orderNoList)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    private void insertTransLog(SettleCertResult result, List<StageOrder> stageOrders) {
        Date now = new Date();
        stageOrders.forEach(v -> {
            TransLog transLog = new TransLog();
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBank(v.getFund());
            transLog.setUid(v.getUid());
            transLog.setStageOrderNo(v.getStageOrderNo());
            transLog.setResult(result.getStatus().name());
            transLog.setMessage(result.getRetMsg());
            transLog.setRespInfo(result.getRetMsg());
            transLog.setTransType(TransCodeEnum.SETTLE_CERT_NOTIFY_FUND.name());
            transLog.setSubTransType(v.getFund() + "_" + TransCodeEnum.SETTLE_CERT_NOTIFY_FUND.name());
            transLog.setMerchDate(now);
            transLog.setCreatedAt(now);
            transLog.setUpdatedAt(now);
            transLogService.insertTransLog(transLog);
        });
    }

    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        return null;
    }
}
