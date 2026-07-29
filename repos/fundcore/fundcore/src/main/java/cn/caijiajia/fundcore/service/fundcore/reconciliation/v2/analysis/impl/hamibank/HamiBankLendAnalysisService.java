package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.hamibank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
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
 * Created by huangshimin on 2020-02-14.
 */
@Slf4j
@Service(value = "hamibankLoanAnalysisService")
public class HamiBankLendAnalysisService implements IAnalysisService {

    /**
     * 紫金农商放款对账文件解析
     *
     * @param fileStr
     * @param type
     * @return
     */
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
//                        String loanApplyNo = jsonObject.getString("loanApplyNo");
                        String loanNo = jsonObject.getString("loanNo");
                        String lendStatus = jsonObject.getString("lendStatus");
                        BigDecimal lendAmout = new BigDecimal(jsonObject.getString("lendAmount")).multiply(BigDecimal.valueOf(100));
                        String lendDate = jsonObject.getString("lendDate");
                        TransResultStatus status = TransResultStatus.UNKNOWN;
                        if ("S".equals(lendStatus)) {
                            status = TransResultStatus.SUCCESS;
                        } else if ("F".equals(lendStatus)) {
                            status = TransResultStatus.FAILED;
                        }
                        LendReconInfo reconInfo = LendReconInfo.builder()
                                .reconType(ReconType.LOAN.toString())
                                .transStatus(status)
                                .transId(loanNo)
                                .transAmt(lendAmout)
                                .transDate(lendDate)
                                .originData(JSONObject.toJSONString(jsonObject))
                                .build();
                        list.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("哈密放款对账文件解析失败",e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);

        }
    }
}

