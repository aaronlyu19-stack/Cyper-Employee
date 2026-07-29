package cn.caijiajia.fundcore.service.repair.contract;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @desc ：浦发 放款协议修复
 * @auth ：majc
 * @date ：2024/3/13
 **/
@Slf4j
@Service
public class SpdBankLendContractRepairService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;


    public void repair(String json) {
        // 根据 指定分隔符 获取多个订单号
        String[] split = json.split(",");
        for (String orderNo : split) {
            hand(orderNo);
        }
    }

    private void hand(String orderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        List<String> stageOrderStatusList = Arrays.asList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name());
        if (stageOrder == null || !stageOrderStatusList.contains(stageOrder.getFundStatus())) {
            log.error("订单号：{}，不存在", orderNo);
            return;
        }
        QuotaHandleResult quotaHandleResult = JSONObject.parseObject(stageOrder.getRespInfo(), QuotaHandleResult.class);
        LendProcessParam lendProcessParam = new LendProcessParam();
        lendProcessParam.setLendResult(quotaHandleResult);
        lendProcessParam.setFormNO(quotaHandleResult.getFormNO());
        lendProcessParam.setLoanNo(quotaHandleResult.getLoanNo());
        QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                .lendProcessParam(lendProcessParam)
                .orderNo(orderNo)
                .build();
        String jsonString = JSONObject.toJSONString(quotaHandleInfoBo);
        quotaHandleResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.LEND_CONTRACT_DOWNLOAD, jsonString, QuotaHandleResult.class);
        if (quotaHandleResult == null) {
            log.info("浦发借款合同下载异常，请重试,{}", jsonString);
        }

    }
}
