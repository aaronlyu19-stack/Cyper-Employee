package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by huangshimin on 2022-04-20.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.SNCFC)
public class SncfcRepayReconFileParser extends AbstractClearingRepayReconHandler {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> objects = new ArrayList<>();
        try {
            String[] strArr = fileStr.split("\\|");
            if (!"DC".equals(strArr[10])) {
                StageOrder order = stageOrderService.getStageOrderByTransSerial(strArr[1]);
                if ("FR".equals(strArr[10])) {
                    splitSettlePlan(objects, order, strArr[3], strArr[2], strArr, fileStr);
                } else {
                    RepayReconInfo param = RepayReconInfo.builder()
                            .transId(order.getLoanReceiptNo())
                            .reconType(ReconType.REPAY.name())
                            .stage(strArr[3])
                            .transDate(strArr[2])
                            .totalAmount(new BigDecimal(strArr[4]))
                            .transStatus("Y".equals(strArr[12]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                            .actualRepaidPrincipal(Integer.valueOf(strArr[5]))
                            .actualRepaidInterest(Integer.valueOf(strArr[6]))
                            .originData(fileStr)
                            .build();
                    objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
                }
            }
        } catch (Exception e) {
            log.warn("苏宁还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);

        }


        return objects;
    }

    private void splitSettlePlan(List<JSONObject> objects, StageOrder order, String stageNo, String repayDate, String[] strArr, String fileStr) {
        Integer interest = Integer.valueOf(strArr[6]);
        String stageOrderNo = order.getStageOrderNo();
        Integer termNo = Integer.valueOf(stageNo);
        List<StagePlan> stagePlans = querySettlePlans(stageOrderNo, termNo);
        for (int i = 0; i < stagePlans.size(); i++) {
            StagePlan plan = stagePlans.get(i);
            RepayReconInfo param = RepayReconInfo.builder()
                    .transId(order.getLoanReceiptNo())
                    .reconType(ReconType.REPAY.name())
                    .stage(String.valueOf(plan.getStageNo()))
                    .transDate(repayDate)
                    .totalAmount(termNo.equals(plan.getStageNo()) ? new BigDecimal(plan.getPrincipal() + interest) : new BigDecimal(plan.getPrincipal()))
                    .actualRepaidPrincipal(plan.getPrincipal())
                    .actualRepaidInterest(termNo.equals(plan.getStageNo()) ? interest : 0)
                    .transStatus("Y".equals(strArr[12]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                    .originData(fileStr)
                    .build();
            objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
        }
    }

    private List<StagePlan> querySettlePlans(String stageOrderNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrderNo).andStageNoGreaterThanOrEqualTo(stageNo)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("stage_no desc");
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    /**
     * 判断是否为头部或尾部
     *
     * @param curLine
     * @return
     */
    @Override
    public boolean isHeadOrTail(String curLine) {
        List<String> stringList = Splitter.on("|").splitToList(curLine);
        if (stringList.size() == 2) {
            return true;
        }
        return false;
    }
}
