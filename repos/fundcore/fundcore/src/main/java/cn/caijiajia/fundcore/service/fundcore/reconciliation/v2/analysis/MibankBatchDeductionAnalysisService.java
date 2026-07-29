package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Service
@Slf4j
public class MibankBatchDeductionAnalysisService implements IAnalysisProcessService {

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str) && !str.startsWith("H|") && !str.startsWith("F|")) {
                    String[] context = str.split("\\|");
                    JSONObject object = new JSONObject();
                    object.put("loanNo", context[3]);
                    list.add(object);
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }


    @Override
    public void process(JSONObject jsonObject) {
        String loanNo = jsonObject.getString("loanNo");
        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        if (order != null) {
            commonOrderQueryService.syncLoanStage(order, true);
        } else {
            log.info("小米批扣还款通知的订单不存在,loanNo={}", loanNo);
        }
    }
}
