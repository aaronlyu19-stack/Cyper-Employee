package cn.caijiajia.fundcore.job.esign.snbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.LendReconService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class SnbankLendReconService extends LendReconService {

    @Override
    protected String assembFileName(String dateStr, String type) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(type).append("/");
        fileNameBuilder.append(dateStr);
        fileNameBuilder.append("/").append("LOAN100217").append(dateStr).append(".txt");

        log.info("苏宁银行放款对账文件路径：{}", fileNameBuilder);
        // S3对账文件路径
        return fileNameBuilder.toString();
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StageOrder stageOrder = (StageOrder) map.get(ReconConstants.STAGE_ORDER);

        TransResultStatus transResultStatus = convertLoanHbStatus(stageOrder);
        boolean reconResult = object.get(ReconConstants.TRANS_STATUS).equals(transResultStatus)
                || (TransResultStatus.UNKNOWN.equals(transResultStatus));

        // 如果对账状态不一致，记录状态差异
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.STATUS_DIF);
            JSONObject json = new JSONObject();
            json.put("hbStatus", stageOrder.getHbStatus());
            json.put("bankStatus", object.get(ReconConstants.TRANS_STATUS).toString());
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        reconResult = stageOrder.getAmount().equals(object.getInteger(ReconConstants.TRANS_AMT));

        // 如果对账金额不一致，记录金额差异
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
            JSONObject json = new JSONObject();
            json.put("hbAmount", stageOrder.getAmount());
            json.put("bankAmount", object.getInteger(ReconConstants.TRANS_AMT).toString());
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        // 对账状态及金额一致则成功
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        reconCounts.getLoanSuccessCount().getAndIncrement();
        return true;
    }
}
