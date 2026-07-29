package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.stageplan.ReconStagePlanBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.AmountUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

@Service
@Slf4j
public class SrcbankSyncStagePlanAnalysisService implements IAnalysisProcessService {

    //理赔缩期
    public static final String CLAIM = "CLAIM";

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    String[] context = str.split("\\|");

                    //1.只处理逾期的分期 2.对于结清的数据落值通过还款接口和还款对账文件等
                    if("1".equals(context[11])){
                        ReconStagePlanBo planBo = ReconStagePlanBo.builder()
                                .loanNo(context[0])
                                .currentStatus(BankPlanStatusEnum.OVERDUE)
                                .stageNo(Integer.parseInt(context[2]))
                                .principal(AmountUtil.yuanToFen(context[6]))
                                .damageFee(AmountUtil.yuanToFen(context[8]))
                                .totalAmount(AmountUtil.yuanToFen(context[5]))
                                .build();
                        list.add((JSONObject.parseObject(JSONObject.toJSONString(planBo))));
                    }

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
        ReconStagePlanBo planBo = jsonObject.toJavaObject(ReconStagePlanBo.class);
        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(planBo.getLoanNo());
        if (order == null) {
            log.info("srcbank同步期供订单不存在,loanNo={}", planBo.getLoanNo());
            return;
        }
        List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(Collections.singletonList(planBo.getStageNo()), order.getStageOrderNo());
        if (CollectionUtils.isNotEmpty(stagePlans)) {

            StagePlan oldPlan = stagePlans.get(0);
            if(!StagePlanStatusEnum.PAY_OFF.name().equals(oldPlan.getFundStatus())){
                StagePlan newPlan = new StagePlan();
                newPlan.setId(oldPlan.getId());
                //总金额
                newPlan.setDamageFee(planBo.getDamageFee());
                newPlan.setTotalAmount(planBo.getTotalAmount());
                stagePlanService.updateStagePlanSelective(newPlan);
            }
        }
    }

}
