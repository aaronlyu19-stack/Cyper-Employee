package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 *
 * "FS：全部结清；
 * NF：按期还款；
 * NM：逾期还款；
 * COMPENSATORY：代偿；
 * BUY_BACK：买断；"
 * Created by huangshimin on 2022-01-01.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.HAIERCASH)
public class HaiercashRepayReconFileParser extends AbstractClearingRepayReconHandler {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanMapper stagePlanMapper;

    private static final List<String> IGNORE_REPAT_TYPE = Lists.newArrayList("COMPENSATORY", "BUY_BACK");

    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> objects = new ArrayList<>();
        try {
            List<String> stringList = Splitter.on("<#>").splitToList(fileStr);

            // 借据号
            String loanNo = stringList.get(2);
            // 还款渠道
            String repayChannel = stringList.get(1);
            // 期次
            String stageNo = Objects.equals("客服还款", repayChannel) ? stringList.get(12) : stringList.get(13);
            // 真实还款时间
            String repayDate = stringList.get(5);
            // 真实还款金额
            BigDecimal repayAmt = new BigDecimal(stringList.get(7)).multiply(BigDecimal.valueOf(100));
            // 还款类型
            String repayType = stringList.get(4);

            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);


            if (order == null || IGNORE_REPAT_TYPE.contains(repayType) || !loanNo.startsWith("HCF-HBRD")) {
                return objects;
            }

            if ("FS".equals(repayType)) {
                splitSettlePlan(objects, order, stageNo, repayDate, stringList, fileStr);
            } else {
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(order.getLoanReceiptNo())
                        .reconType(ReconType.REPAY.name())
                        .stage(stageNo)
                        .transDate(repayDate)
                        .totalAmount(repayAmt)
                        .transStatus(TransResultStatus.SUCCESS)
                        .actualRepaidPrincipal(MoneyUtil.yuan2Fen(stringList.get(8)))
                        .actualRepaidInterest(MoneyUtil.yuan2Fen(stringList.get(9)))
                        .actualRepaidBreachEarlySettle(MoneyUtil.yuan2Fen(stringList.get(10)))
                        .originData(fileStr)
                        .build();
                objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        } catch (Exception e) {
            log.warn("解析海尔消金还款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析海尔消金还款对账文件失败：%s", fileStr));
        }
        return objects;
    }

    private void splitSettlePlan(List<JSONObject> objects, StageOrder order, String stageNo, String repayDate, List<String> stringList, String fileStr) {
        Integer integer  = MoneyUtil.yuan2Fen(new BigDecimal(stringList.get(9)));
        Integer fee  = MoneyUtil.yuan2Fen(new BigDecimal(stringList.get(10)));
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
                    .totalAmount(termNo.equals(plan.getStageNo()) ? new BigDecimal(IntegerUtil.add(plan.getPrincipal(), integer, fee)) : new BigDecimal(plan.getPrincipal()))
                    .actualRepaidPrincipal(plan.getPrincipal())
                    .actualRepaidInterest(termNo.equals(plan.getStageNo()) ? integer : 0)
                    .actualRepaidBreachEarlySettle(termNo.equals(plan.getStageNo()) ? fee : 0)
                    .transStatus(TransResultStatus.SUCCESS)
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
}
