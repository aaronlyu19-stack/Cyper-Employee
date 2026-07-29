package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.bo.reconciliation.ArrayMappingParse;
import cn.caijiajia.fundcore.bo.reconciliation.aibank.AibankRepayFileBo;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.repair.RepairOrderService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * Created by zhanghao on 2019/8/16.
 */
@Slf4j
@Service(value = "aibankRepayAnalysisService")
public class AibankRepayAnalysisService implements IAnalysisService {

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
                        AibankRepayFileBo aibankRepayFileBo = ArrayMappingParse.arrayMappingBeanV2(context, AibankRepayFileBo.class);
                        list.add(transferRepayFileBo(aibankRepayFileBo));
                    }
                }
            }
        }
        list.removeAll(Collections.singleton(null));
        return list;
    }


    /**
     * 还款对账文件的解析和构建
     * @param aibankRepayFileBo  还款对账文件明细业务对象
     * @return
     */
    private JSONObject transferRepayFileBo(AibankRepayFileBo aibankRepayFileBo) {
        log.info("开始解析：{}", JSON.toJSONString(aibankRepayFileBo));
        return Optional.ofNullable(aibankRepayFileBo).map(repayFileBo -> {
            RepayReconInfo repayReconInfo = new RepayReconInfo();
            repayReconInfo.setReconType(ReconType.REPAY.toString());
            if (repayFileBo.getStatus().equals("1")) {
                // 还款成功
                repayReconInfo.setTransStatus(TransResultStatus.SUCCESS);
            } else {
                // 失败
                repayReconInfo.setTransStatus(TransResultStatus.FAILED);
            }
            // 归还总金额 = 归还本金 + 归还利息 + 归还罚息 + 归还费用
            repayReconInfo.setTransAmt(MoneyUtil.yuan2FenDecimal(repayFileBo.getTotalAmt()));
            // 交易流水号
            repayReconInfo.setTransId(repayFileBo.getOuterLoanId() + repayFileBo.getScheduleNo() + "-" + repayFileBo.getScheduleNo());
            // 还款渠道, 1-主动还款，2-代扣还款，3-代偿还款
            repayReconInfo.setRepayMode(repayFileBo.getPaymentChannel());
            // 还款期数
            repayReconInfo.setStage(repayFileBo.getScheduleNo());
            // 这里的订单号是资方的订单号  需要将老的订单号跟数据库中新的订单号做映射（超放数据修复）
            // 还款借据号  数禾这边儿的订单号
            repayReconInfo.setStageOrder(orderNoMapping(repayFileBo.getOuterLoanId()));
            // 还款日期
            repayReconInfo.setTransDate(repayFileBo.getTransactionDate());
            // 还款文件原始数据
            repayReconInfo.setOriginData(JSON.toJSONString(repayFileBo));
            // 还款本金
            repayReconInfo.setPrincipal(MoneyUtil.yuan2FenDecimal(repayFileBo.getPrincipalRepay()));

            // 实还本金
            repayReconInfo.setActualRepaidPrincipal(MoneyUtil.yuan2Fen(repayFileBo.getPrincipalRepay()));
            // 实还利息
            repayReconInfo.setActualRepaidInterest(MoneyUtil.yuan2Fen(repayFileBo.getInterestRepay()));
            // 实还罚息
            repayReconInfo.setActualRepaidPenalty(MoneyUtil.yuan2Fen(repayFileBo.getPenaltyRepay()));
            // 实还费用
            repayReconInfo.setActualRepaidFee(MoneyUtil.yuan2Fen(repayFileBo.getFeeRepay()));
            repayReconInfo.setRepayNo(repayFileBo.getOuterTransactionId());

            return JSONObject.parseObject(JSON.toJSONString(repayReconInfo));

        }).orElse(null);
    }

    /**
     * 修复11.17号超放数据专用 通过老订单号获取新的订单号
     * @param originOrderNo
     * @return
     */
    private String orderNoMapping (String originOrderNo) {
        return repairOrderService.getLoanOrderNo(originOrderNo);
    }
}
