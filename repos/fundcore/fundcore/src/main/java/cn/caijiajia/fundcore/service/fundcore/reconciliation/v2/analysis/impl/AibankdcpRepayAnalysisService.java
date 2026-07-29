package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.repair.RepairOrderService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Created by zhanghao on 2019/8/16.
 */
@Slf4j
@Service(value = "aibankdcpRepayAnalysisService")
public class AibankdcpRepayAnalysisService implements IAnalysisService {

    @Autowired
    private RepairOrderService repairOrderService;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> list = new ArrayList<>();
        if (StringUtils.isNotBlank(fileStr)) {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    String str = scanner.nextLine();
                    if (!Strings.isNullOrEmpty(str)) {
                        String[] context = str.split("\\|");
                        JSONObject aibankdcpRepayFile = new JSONObject();

                        aibankdcpRepayFile.fluentPut(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
                        if ("1".equals(context[13])) {
                            aibankdcpRepayFile.fluentPut(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.toString());
                        } else {
                            aibankdcpRepayFile.fluentPut(ReconConstants.TRANS_STATUS, TransResultStatus.FAILED.toString());
                        }
                        aibankdcpRepayFile.fluentPut(ReconConstants.TRANS_AMT, MoneyUtil.yuan2Fen(new BigDecimal(context[8])));
                        aibankdcpRepayFile.fluentPut(ReconConstants.TRANS_ID, context[0]);
                        aibankdcpRepayFile.fluentPut("repayMode", context[9]);
                        aibankdcpRepayFile.fluentPut(ReconConstants.STAGE, Integer.parseInt(context[3]));
                        aibankdcpRepayFile.fluentPut(ReconConstants.STAGE_ORDER, orderNoMapping(context[1]));
                        aibankdcpRepayFile.fluentPut(ReconConstants.TRANS_DATE, context[11]);
                        aibankdcpRepayFile.fluentPut(ReconConstants.ORIGIN_DATA, str);
                        aibankdcpRepayFile.fluentPut("principalRepay", MoneyUtil.yuan2Fen(new BigDecimal(context[4])));

                        aibankdcpRepayFile.fluentPut(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, MoneyUtil.yuan2Fen(new BigDecimal(context[4])));
                        aibankdcpRepayFile.fluentPut(ClearingReconConstant.ACTUAL_REPAID_INTEREST, MoneyUtil.yuan2Fen(new BigDecimal(context[5])));
                        aibankdcpRepayFile.fluentPut(ClearingReconConstant.ACTUAL_REPAID_PENALTY, MoneyUtil.yuan2Fen(new BigDecimal(context[6])));
                        aibankdcpRepayFile.fluentPut(ClearingReconConstant.ACTUAL_REPAID_FEE, MoneyUtil.yuan2Fen(new BigDecimal(context[7])));

                        if ("3".equals(context[9])) {
                            aibankdcpRepayFile.fluentPut(ClearingReconConstant.ACTUAL_LABEL, ClearingRepayLabelEnum.BUYBACK.getCode());
                        }
                        list.add(aibankdcpRepayFile);
                    }
                }
            }
        }
        log.info("aibankdcp还款对账文件内容：{}", JSONObject.toJSONString(list));
        return list;
    }

    /**
     * 修复超放数据专用 通过老订单号获取新的订单号
     *
     * @param originOrderNo
     * @return
     */
    private String orderNoMapping(String originOrderNo) {
        return repairOrderService.getLoanOrderNo(originOrderNo);
    }
}
