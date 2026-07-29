package cn.caijiajia.fundcore.service;

import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2023/3/7
 */
@Slf4j
@Service
public class LanZhouEsginService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ContractSignLogService contractSignLogService;

    private static final String BANK = "LANZHOUBANK";
    private static final String contractType = "lzbank.jkht";

    /**
     * 放款实时同步调用资方电子签章接口
     *
     * @param orderNo 订单号
     * @return true-签章成功 false-签章失败
     */
    public boolean realtimeSign(String orderNo) {
        ContractLog contractLog = contractLogService.queryContractLog(orderNo, contractType);
        String filePath = Optional.ofNullable(contractLog).map(ContractLog::getS3Path).orElse(null);
        if (filePath == null) {
            log.warn("兰州银行实时签章-协议不存在, orderNo={}", orderNo);
            return false;
        }

        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("orderNo", orderNo);
            jsonObject.put("filePath", filePath);
            String reqStr = jsonObject.toJSONString();
            log.info("兰州银行实时签章请求, orderNo={}, req={}", orderNo, reqStr);

            CommonResult result = fundGatewayAdaptor.sendMsg(BANK, TransCodeEnum.CONTRACT_RECHARGE, reqStr, CommonResult.class);
            if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                log.info("兰州银行实时签章成功, orderNo={}", orderNo);
                return true;
            }

            log.warn("兰州银行实时签章返回失败, orderNo={}, result={}", orderNo, JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("兰州银行实时签章调用异常, orderNo={}", orderNo, e);
        }

        return false;
    }

    public void rechargeEsgin(Date generateDate, List<String> orders) {
        List<StageOrder> stageOrders;
        if (CollectionUtils.isEmpty(orders)) {
            stageOrders = stageOrderService.querySuccessStageOrder(generateDate);
        } else {
            stageOrders = stageOrderService.queryOrders(orders);
        }
        if (!stageOrders.isEmpty()) {
            List<String> orderNos = stageOrders.stream().map(StageOrder::getStageOrderNo).collect(Collectors.toList());
            for (String orderNo : orderNos) {
                ContractLog contractLog = contractLogService.queryContractLog(orderNo, contractType);
                String filePath = Optional.ofNullable(contractLog).map(ContractLog::getS3Path).orElse(null);
                if (filePath != null) {
                    //调用资方签章系统
                    //TODO
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("orderNo", orderNo);
                    jsonObject.put("filePath", filePath);
                    String reqStr = jsonObject.toJSONString();
                    fundGatewayAdaptor.sendMsg("LANZHOUBANK", TransCodeEnum.CONTRACT_RECHARGE, reqStr, CommonResult.class);
                }
            }
        }
    }
}
