package cn.caijiajia.fundcore.job.esign.vpfbcfc;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * 唯品消金 - 协议回灌下载
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.VPFBCFC)
public class VpfbcfcEsignDownLoadServiceImpl implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 协议回灌文件再在
     * @param orderNo
     * @param execDate
     * @param type
     */
    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        try {
            // 文件转移
            transfer(stageOrder, execDate);
        } catch (Exception e) {
            log.warn("执行文件转移失败：[{}]", e.getMessage());
        }
    }

    /**
     * 获取资方返回的用户ID，即[credit_info].certNo
     * @param stageOrder
     * @return
     */
    private String getCertNo(StageOrder stageOrder){
        LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
        CreditApplyResult creditApplyResult =  Optional.ofNullable(lendProcessParam.getCreditResult()).orElse(null);
        if(Objects.nonNull(creditApplyResult)){
            return creditApplyResult.getCertNo();
        }
        return "";
    }

    /**
     * 执行文件传输 (报文网关做转存)
     *
     * @param order
     * @return
     */
    private void transfer(StageOrder order, Date execDate) {

        JSONObject transBo = new JSONObject();
        transBo.put("stageOrderNo", order.getStageOrderNo());
        transBo.put("applyNo", order.getTransSerial());
        transBo.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        transBo.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
        transBo.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        transBo.put("loanNo", order.getLoanReceiptNo());
        transBo.put("transSerial", order.getTransSerial());
        transBo.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));
        transBo.put("creditApplyNo",order.getCreditApplyNo());
        //用户编号userId
        transBo.put("certNo",getCertNo(order));
        ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(order.getFund(),
                TransCodeEnum.CONTRACT_DOWN, JSON.toJSONString(transBo), ObtainContractIdResp.class);

        if (!Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS)) {
            log.warn("{}执行文件传输失败,fundgw请求参数：{}", order.getFund(), JSON.toJSONString(transBo));
        }
    }
}
