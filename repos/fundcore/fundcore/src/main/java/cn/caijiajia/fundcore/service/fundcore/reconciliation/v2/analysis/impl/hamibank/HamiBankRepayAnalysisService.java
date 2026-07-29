package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.hamibank;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by huangshimin on 2020-03-17.
 */
@Service(value = "hamibankRepayAnalysisService")
@Slf4j
public class HamiBankRepayAnalysisService implements IAnalysisService {


    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> list = new ArrayList<>();
        try {
            if (StringUtils.isNotBlank(fileStr)) {
                fileStr = "[" + fileStr + "]";
                JSONArray jsonArray = JSONArray.parseArray(fileStr);
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    if (null != jsonObject) {
                        String loanNo = jsonObject.getString("loanNo");
                        String repayDate = jsonObject.getString("repayDate");
                        BigDecimal chargeAmout = new BigDecimal(jsonObject.getString("chargeAmout")).multiply(BigDecimal.valueOf(100));
                        String repayStatus = jsonObject.getString("repayStatus");
                        String repayMode = jsonObject.getString("repayMode");
                        String repayStage = jsonObject.getString("repayStage");

                        TransResultStatus status = TransResultStatus.UNKNOWN;
                        if ("S".equals(repayStatus)) {
                            status = TransResultStatus.SUCCESS;
                        } else if ("F".equals(repayStatus)) {
                            status = TransResultStatus.FAILED;
                        }
                        JSONObject object = new JSONObject();
                        object.put(ReconConstants.TRANS_ID, loanNo);
                        object.put(ReconConstants.TRANS_DATE, repayDate);
                        object.put(ReconConstants.TRANS_STATUS, status.name());
                        object.put(ReconConstants.ORIGIN_DATA, JSONObject.toJSONString(jsonObject));
                        object.put(ReconConstants.TRANS_AMT, chargeAmout);
                        object.put(ReconConstants.RECON_TYPE, ReconType.REPAY.name());
                        object.put(ReconConstants.STAGE, repayStage);
                        object.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, MoneyUtil.yuan2Fen(jsonObject.getString("chargePrincipal")));
                        object.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, MoneyUtil.yuan2Fen(jsonObject.getString("chargeInterest")));
                        object.put("repayMode", repayMode);
                        list.add(object);

                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("哈密还款对账文件解析失败",e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);

        }
    }
}
