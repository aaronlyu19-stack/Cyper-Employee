package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.fundcore.constant.ErrorResponse.*;

/**
 * 苏宁银行还款试算
 *
 * @author liuchenglong
 * @date 2022/09/20/13:40
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SNBANK, supportBanks = {BankEnum.CZBANK})
public class SnbankRepayTrialServiceImpl implements IRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        if (Objects.isNull(stageOrder)) {
            throw new CjjClientException(NOT_FOUND_STAGE_ORDER_CODE, NOT_FOUND_STAGE_ORDER_MSG);
        }
        RepayTransBo repayTransBo = assembleRepayTransBo(stageOrder);
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        if (repayTrialResp != null
                && Objects.equals(repayTrialResp.getStatus(), StatusEnum.SUCCESS)
                && repayTrialResp.getTrialAmount() != null) {
            // 元转分
            return repayTrialResp.getTrialAmount().movePointRight(2).setScale(0, RoundingMode.DOWN).intValue();
        }
        String errorMessage = repayTrialResp != null && StringUtils.isNotBlank(repayTrialResp.getRetMsg())
                ? repayTrialResp.getRetMsg() : REPAY_ERROR_MSG;
        throw new CjjClientException(REPAY_ERROR_CODE, errorMessage);
    }

    private RepayTransBo assembleRepayTransBo(StageOrder stageOrder) {
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .resultMap(getResultMap())
                .uid(stageOrder.getUid())
                .repayReq(RepayReq.builder()
                        .uid(stageOrder.getUid())
                        .orderNo(stageOrder.getStageOrderNo())
                        .cardNo(stageOrder.getLendCardNo()).build())
                .orderNo(stageOrder.getStageOrderNo())
                .loanNo(stageOrder.getLoanReceiptNo())
                .transSerial(stageOrder.getTransSerial())
                .build();
        JSONObject obtainData = obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo);
        if (repayTransBo.getDataJson() != null) {
            repayTransBo.getDataJson().putAll(obtainData);
            return repayTransBo;
        }
        repayTransBo.setDataJson(obtainData);
        return repayTransBo;
    }

    private Map<String, Integer> getResultMap() {
        Map<String, Integer> resultMap = new HashMap<>(2);
        resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.name(), 1);
        return resultMap;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.SNBANK;
    }
}
