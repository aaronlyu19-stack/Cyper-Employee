package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.hrbbcf;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.reconciliation.ArrayMappingParse;
import cn.caijiajia.fundcore.bo.reconciliation.hrbbcf.HrbbcfRepayFileBo;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Description 哈银消金还款对账文件解析
 * @Author zhuangyusong
 * @Date 2020/4/23 4:26 下午
 **/

@Slf4j
@Service(value = "hrbbcfRepayAnalysisService")
public class HrbbcfRepayAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {

        List<JSONObject> list = new ArrayList<>();
        if (StringUtils.isNotBlank(fileStr)) {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    String str = scanner.nextLine();
                    if (!Strings.isNullOrEmpty(str)) {
                        String[] context = str.split("@!@");
                        log.info("hrbbcf.recon.content:{}",context);
                        HrbbcfRepayFileBo hrbbcfRepayFileBo = ArrayMappingParse.arrayMappingBeanV2(context, HrbbcfRepayFileBo.class);
                        list.add(transferRepayFileBo(hrbbcfRepayFileBo));
                    }
                }
            }
        }
        list.removeAll(Collections.singleton(null));
        log.info("hrbbcf parse file content={}", JSONObject.toJSONString(list));
        return list;
    }

    /**
     * 文件内容转换为还呗的标准还款文件BO
     * @param hrbbcfRepayFileBo
     * @return
     */
    private JSONObject transferRepayFileBo(HrbbcfRepayFileBo hrbbcfRepayFileBo) {
        return Optional.ofNullable(hrbbcfRepayFileBo).map(repayFileBo ->{
            JSONObject object = new JSONObject();
            // 对账类型
            object.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
            // 交易状态
            object.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.toString());
            // 交易金额
            object.put(ReconConstants.TRANS_AMT, new BigDecimal(repayFileBo.getIncomeAmt()));
            // 本金发生额
            object.put("principalRepay", new BigDecimal(repayFileBo.getPrinAmt()));
            // 交易流水号
            object.put(ReconConstants.TRANS_ID, repayFileBo.getSeqNo());
            // 还款类型
            object.put("repayMode", repayFileBo.getEvent());
            // 还款期数
            object.put(ReconConstants.STAGE, repayFileBo.getTermNo());
            // 交易日期
            object.put(ReconConstants.TRANS_DATE, repayFileBo.getTranDate());
            // 资方原始数据
            object.put(ReconConstants.ORIGIN_DATA, repayFileBo);
            // 借据号 在对账service中，根据trans_log 获取对应stage_order_no 后处理
//            object.put(ReconConstants.STAGE_ORDER, repayFileBo.getReqSn());
            object.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, repayFileBo.getPrinAmt());
            object.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, repayFileBo.getIntAmt());
            object.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, repayFileBo.getPnltIntAmt());
            object.put(ClearingReconConstant.ACTUAL_REPAID_FEE, repayFileBo.getFundFeeAmt());
            return object;
        }).orElse(null);

    }
}
