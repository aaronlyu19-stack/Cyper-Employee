package cn.caijiajia.fundcore.job.esign.msfund;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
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

@Slf4j
@Service
@SupportBank(value = BankEnum.MSFUND)
public class MsfundEsignDownLoadServiceImpl implements IEsignDownLoadService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private Configs configs;

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        try{
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
            this.transfer(stageOrder,execDate, BizSupportEnum.CREDIT.name());
            this.transfer(stageOrder,execDate,BizSupportEnum.LEND.name());
        }catch (Exception e){
            log.warn("rechargeEsignDownLoad-执行文件传输失败", e);
        }

    }

    /**
     *  蒙商消金 贷后资料下载申请 → 贷后资料下载申请结果查询 → 贷后资料下载
     * @param order 订单信息
     * @param execDate 执行日期
     * @param actionPhase 授信or放款
     * @return
     */
    protected void transfer(StageOrder order, Date execDate, String actionPhase) {
        try{
            // FileGW扩展字段
            JSONObject transBo = new JSONObject();
            transBo.put("stageOrderNo", order.getStageOrderNo());
            transBo.put("applyNo", order.getTransSerial());
            transBo.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
            transBo.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
            transBo.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
            transBo.put("loanNo", order.getLoanReceiptNo());
            transBo.put("transSerial", order.getTransSerial());
            transBo.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));
            transBo.put("creditApplyNo",JSONObject.parseObject(order.getRespInfo()).getString("creditApplyNo"));
            transBo.put("actionPhase",actionPhase);
            //授信协议公共请求参数，申请和查询保持一致
            transBo.put("creditSerialNo",UUID.randomUUID().toString());
            //放款协议公共请求参数，申请和查询保持一致
            transBo.put("lendSerialNo",UUID.randomUUID().toString());

            //贷后资料下载申请
            ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_APPLY,
                    JSON.toJSONString(transBo), ObtainContractIdResp.class);

            if (Objects.isNull(obtainContractIdResp) || !Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS) ) {
                log.warn("{}贷后资料下载申请失败，fundgw请求参数：{}，result:{}",
                        order.getFund(), JSON.toJSONString(transBo), JSON.toJSONString(obtainContractIdResp));
                return ;
            }

            //贷后资料下载申请结果查询
            ObtainContractIdResp contractQueryResp = queryWithRetry(transBo,order);

            if (Objects.nonNull(contractQueryResp)
                    && Objects.equals(contractQueryResp.getStatus(), StatusEnum.SUCCESS)
                    && Objects.nonNull(contractQueryResp.getRespJson())) {
                List<Map<String, Object>> authCodes = (List<Map<String, Object>>) contractQueryResp.getRespJson().get("authCodes");
                for(Map<String, Object> authCode : authCodes){
                    transBo.put("imageType", authCode.get("imageType"));
                    transBo.put("authCode",authCode.get("authCode"));

                    ObtainContractIdResp downloadResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_DOWN,
                            JSON.toJSONString(transBo), ObtainContractIdResp.class);
                    if (!Objects.equals(downloadResp.getStatus(), StatusEnum.SUCCESS)) {
                        log.warn("{}执行文件传输失败,fundgw请求参数：{}", order.getFund(), JSON.toJSONString(transBo));
                    }
                }

            }
        }catch (Exception e){
            log.warn("transfer-执行文件传输失败", e);
        }
    }

    /**
     * 蒙商贷后资料下载申请结果查询
     * 按照间隔时间重试一定的次数
     *
     * @param transBo
     * @param order
     * @return
     */
    private ObtainContractIdResp queryWithRetry(JSONObject transBo,StageOrder order) {
        try {
            ObtainContractIdResp contractQueryResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_QUERY,
                    JSON.toJSONString(transBo), ObtainContractIdResp.class);
            int i = 0;

            while (i < getContractQueryRetryTimes(order.getFund()) && StatusEnum.PROCESS.equals(contractQueryResp.getStatus())) {

                long contractQuerySleepTime = getContractQuerySleepTime(order.getFund());
                Thread.sleep(contractQuerySleepTime);
                contractQueryResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_QUERY,
                        JSON.toJSONString(transBo), ObtainContractIdResp.class);
                i++;
            }
            return contractQueryResp;
        }catch (Exception e) {
            log.info("查询重试被中断",e);
        }
        return null;
    }

    /**
     * 贷后资料下载申请结果查询 循环调用等待时间，默认等待：3秒
     *
     * @param bank 资方
     * @return 等待时间
     */
    private long getContractQuerySleepTime(String bank) {
        long contractQuerySleepTime = Optional.ofNullable(configs.getBankProperties().get(bank))
                .map(map -> map.get("contractQuerySleepTime"))
                .map(value -> Long.parseLong(value.toString()))
                .orElse(3000l);

        return contractQuerySleepTime; // 默认值
    }


    /**
     * 贷后资料下载申请结果查询 重试次数，默认重试：5次
     *
     * @param bank 资方
     * @return 重试次数
     */
    private int getContractQueryRetryTimes(String bank){
        int contractQueryRetryTimes = Optional.ofNullable(configs.getBankProperties().get(bank))
                .map(map -> map.get("contractQueryRetryTimes"))
                .map(value -> Integer.parseInt(value.toString()))
                .orElse(5);
        return contractQueryRetryTimes;
    }

}