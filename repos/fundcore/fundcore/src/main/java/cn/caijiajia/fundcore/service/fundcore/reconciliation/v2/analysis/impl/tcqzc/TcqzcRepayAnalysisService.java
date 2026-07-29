package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.tcqzc;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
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
 * Created by huangshimin on 2021-03-15.
 */
@Service(value = "tcqzcRepayAnalysisService")
@Slf4j
public class TcqzcRepayAnalysisService implements IAnalysisService {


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
                        String repayNo = jsonObject.getString("repayNo");
                        String repaidDate = jsonObject.getString("repaidDate");
                        String repayAmout = jsonObject.getString("repayAmout");
                        String repayMode = jsonObject.getString("repayMode");
                        String repayStage = jsonObject.getString("repayStage");
                        JSONObject object = new JSONObject();
                        object.put(ReconConstants.TRANS_ID, loanNo);
                        object.put(ReconConstants.TRANS_DATE, repaidDate);
                        object.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
                        object.put(ReconConstants.ORIGIN_DATA, JSONObject.toJSONString(jsonObject));
                        object.put(ReconConstants.TRANS_AMT, repayAmout);
                        object.put(ReconConstants.RECON_TYPE, ReconType.REPAY.name());
                        object.put(ReconConstants.STAGE, repayStage);
                        object.put("repayMode", repayMode);
                        object.put("repayNo", repayNo);
                        list.add(object);

                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("同程还款对账文件解析失败",e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);

        }
    }
}
