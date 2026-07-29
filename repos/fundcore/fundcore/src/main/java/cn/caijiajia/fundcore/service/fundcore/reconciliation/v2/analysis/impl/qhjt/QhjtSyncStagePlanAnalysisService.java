package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.qhjt;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.StagePlanReconBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "qhjtSyncStagePlanAnalysisService")
public class QhjtSyncStagePlanAnalysisService implements IAnalysisService {
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new LinkedList<>();
            while (scanner.hasNextLine()) {
                String jsonStr = scanner.nextLine();
                if (Strings.isNullOrEmpty(jsonStr)) {
                    continue;
                }

                JSONObject jsonObj = JSONObject.parseObject(jsonStr);
                TransResultStatus status = getTransResultStatus(jsonObj);
                StagePlanReconBo stagePlanReconBo = buildStagePlanBo(jsonObj, status);
                list.add(JSONObject.parseObject(JSONObject.toJSONString(stagePlanReconBo)));
            }

            return list;
        } catch (Exception e) {
            log.warn("[奇虎借条]还款计划文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    private TransResultStatus getTransResultStatus(JSONObject jsonObj) {
        TransResultStatus status = TransResultStatus.UNKNOWN;

        if ("P".equals(jsonObj.getString("loanStatus"))) {
            status = TransResultStatus.SUCCESS;
        }

        return status;
    }

    private StagePlanReconBo buildStagePlanBo(JSONObject jsonObj, TransResultStatus status) {
        JSONArray planJsonList = jsonObj.getJSONArray("planList");
        List<StagePlanReconBo.StagePlanBo> stagePlanBos = new ArrayList<>();
        for (int i = 0; i < planJsonList.size(); i++) {
            JSONObject planJson = planJsonList.getJSONObject(i);
            if (!planJson.isEmpty()) {
                StagePlanReconBo.StagePlanBo stagePlanBo = new StagePlanReconBo.StagePlanBo();
                stagePlanBo.setStageNo(planJson.getInteger("currTerm"));
                JSONObject shdPayItems = planJson.getJSONObject("shdPayItems");
                JSONObject paidItems = planJson.getJSONObject("paidItems");
                JSONObject extraParamJson = new JSONObject();
                extraParamJson.put("shdPayPenalty", shdPayItems.getString("penaltyFee"));
                extraParamJson.put("shdPayProcedureFee", shdPayItems.getString("instFee"));
                extraParamJson.put("realPayPrincipal", paidItems.getString("principle"));
                extraParamJson.put("realPayInterest", paidItems.getString("interest"));
                extraParamJson.put("realPayPenalty", paidItems.getString("penaltyFee"));
                extraParamJson.put("realPayProcedureFee", paidItems.getString("instFee"));
                extraParamJson.put("exceedDays", planJson.getInteger("exceedDays"));
                stagePlanBo.setExtraParams(extraParamJson.toJSONString());
                stagePlanBos.add(stagePlanBo);
            }
        }
        log.info("qhjt stagePlanBos:{}", JSONObject.toJSONString(stagePlanBos));
        return StagePlanReconBo.builder()
                .loanNo(jsonObj.getString("loanNo"))
                .plans(stagePlanBos)
                .transStatus(status)
                .build();
    }
}
