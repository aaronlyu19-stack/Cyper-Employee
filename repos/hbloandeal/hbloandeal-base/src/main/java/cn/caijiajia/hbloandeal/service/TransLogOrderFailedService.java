package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.hbloandeal.common.bo.RebuildLendRecordResponse;
import cn.caijiajia.hbloandeal.common.constant.BaseEnum;
import cn.caijiajia.hbloandeal.common.constant.StageOrderStatusEnum;
import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.TransType;
import cn.caijiajia.hbloandeal.service.translog.TransLogCoreService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.Req.TransLogReq;
import cn.caijiajia.loanproduct.common.constant.TransLogExtendKey;
import cn.caijiajia.loanproduct.common.constant.TransStatusType;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanproduct.domain.TransLogExtend;
import cn.caijiajia.loanproduct.mapper.TransLogExtendMapper;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class TransLogOrderFailedService {
    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private TransLogCoreService transLogCoreService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private TransLogExtendMapper transLogExtendMapper;

    @Resource
    private CustomerSdkSupportService customerSdk;


    public RebuildLendRecordResponse rebuildLendRecord(String uid, String orderNo) {
        List<String> orderNos = new ArrayList<>();
        orderNos.add(orderNo);
        StageOrdersResp stageOrdersResp = loanFeignClient.getOrdersInfo(uid, null, orderNos, null, true, null);

        if (stageOrdersResp != null && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
            OrdersInfo orderInfo = stageOrdersResp.getOrdersInfoList().get(0);
            String status = TransStatusEnum.LEND_UNKNOWN.name();
            if (StageOrderStatusEnum.LENDING.name().equals(orderInfo.getLendStatus()) || StageOrderStatusEnum.EXCEED.name().equals(orderInfo.getLendStatus())) {
                status = TransStatusEnum.LEND_SUCCESS.name();
            }
            if (StageOrderStatusEnum.LEND_FAIL.name().equals(orderInfo.getLendStatus())
                    || StageOrderStatusEnum.LOAN_DENIED.name().equals(orderInfo.getLendStatus())
                    || StageOrderStatusEnum.CANCELLED.name().equals(orderInfo.getLendStatus())) {
                status = TransStatusEnum.LEND_FAILED.name();
            }

            //根据订单重建或更新借款交易流水
            TransLog transLog = transLogCoreService.getLendTransLogByOrderNo(orderInfo.getOrderNo(), TransType.MERCHANT_PAY.name());
            if (transLog != null) {
                return updateTransLogStatusV2(transLog.getTransLogId(), TransStatusType.valueOf(status), 0);
            }
            // 客户中心sdk迁移
            CardWrapper card = customerSdk.getCard(uid, orderInfo.getLendCardId());
            transLog = new TransLog();
            transLog.setTransLogId(UUID.randomUUID().toString());
            transLog.setUid(orderInfo.getUid());
            transLog.setOrderNo(orderInfo.getOrderNo());
            transLog.setTransType(cn.caijiajia.hbloandeal.common.enums.TransType.MERCHANT_PAY.toString());
            transLog.setBusinessType(orderInfo.getBusinessType());
            transLog.setCardBankName(card.getCard().getBankName());
            transLog.setCardNo(card.getCard().getCardNo());
            transLog.setStatus(status);
            transLog.setAmount(orderInfo.getPrincipal());
            transLog.setTransTime(orderInfo.getFirstInterestDate());
            if (commonService.isSeamless(orderInfo.getBank())) {
                Map<String, String> paramsMap = Maps.newHashMap();
                paramsMap.put("assetId", "");
                paramsMap.put("orderNo", orderInfo.getOrderNo());
                paramsMap.put("bank", orderInfo.getBank());
                insertTransLogExtend(transLog.getTransLogId(), TransLogExtendKey.SEAMLESS_REPAY, JSON.toJSONString(paramsMap));
            }
            return insertLpTransLogV2(transLog);
        }
        return RebuildLendRecordResponse.builder()
                .status(BaseEnum.FAILED.name())
                .message("未查询到订单信息")
                .build();
    }


    public RebuildLendRecordResponse saveTransLogV2(TransLog transLog) {

        return RebuildLendRecordResponse.builder()
                .build();
    }

    public RebuildLendRecordResponse updateTransLogStatusV2(String transLogId, TransStatusType status, Integer successAmount) {
        if (StringUtils.isEmpty(transLogId)) {
            return null;
        }
        TransLogReq transLogReq = new TransLogReq();
        transLogReq.setTransLogId(transLogId);
        TransLog transLogInfo = transLogCoreService.getTransLog(transLogReq);
        if (transLogInfo == null) {
            return RebuildLendRecordResponse.builder()
                    .status(BaseEnum.FAILED.name())
                    .message("根据transLogId未查询到相应的记录")
                    .build();
        }
        TransLog transLog = new TransLog();
        transLog.setTransLogId(transLogId);
        transLog.setStatus(status.toString());
        transLog.setSuccessAmount(successAmount);
        transLog.setUpdatedAt(new Date());
        return saveTransLogV2(transLog);
    }

    public RebuildLendRecordResponse insertLpTransLogV2(TransLog transLog) {
        if (transLog == null || StringUtils.isEmpty(transLog.getTransLogId())) {
            return null;
        }
        return saveTransLogV2(transLog);
    }

    public void insertTransLogExtend(String transLogId, String key, String value) {
        TransLogExtend transLogExtend = new TransLogExtend();
        transLogExtend.setTransLogId(transLogId);
        transLogExtend.setKey(key);
        transLogExtend.setValue(value);
        transLogExtendMapper.insertSelective(transLogExtend);
    }
}
