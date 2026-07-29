package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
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
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2021-04-26.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.YGXJCFC)
public class YgxjcfcRepayReconFileParser extends AbstractClearingRepayReconHandler {

    private static final String SUCCESS_CODE = "S";

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> objects = new ArrayList<>();
        try {
            List<String> stringList = Splitter.on("|+|").splitToList(fileStr);

            // 我放用信申请号
            String transSerial = stringList.get(1);
            // 期次
            String stageNo = stringList.get(4);
            // 真实还款时间
            String repayDate = stringList.get(6);
            // 真实还款金额
            BigDecimal repayAmt = new BigDecimal(stringList.get(15)).multiply(BigDecimal.valueOf(100));
            // 入账结果
            String accountResult = stringList.get(21);
            // 核对结果
            String checkResult = stringList.get(22);
            // 扣款结果
            String paymentResult = stringList.get(23);
            // 还款类型 1：正常还款 3：提前结清
            String repayType = stringList.get(8);

            if (SUCCESS_CODE.equals(accountResult)) {
                StageOrder order = stageOrderService.getStageOrderByTransSerial(transSerial);
                if ("3".equals(repayType) && StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus())) {
                    splitSettlePlan(objects, order, stageNo, repayDate, repayAmt, fileStr);
                } else {
                    RepayReconInfo param = RepayReconInfo.builder()
                            .transId(order.getLoanReceiptNo())
                            .reconType(ReconType.REPAY.name())
                            .stage(stageNo)
                            .transDate(repayDate)
                            .totalAmount(repayAmt)
                            .actualRepaidPrincipal(MoneyUtil.yuan2Fen(stringList.get(16)))
                            .actualRepaidInterest(MoneyUtil.yuan2Fen(stringList.get(17)))
                            .actualRepaidPenalty(MoneyUtil.yuan2Fen(stringList.get(18)))
                            .transStatus(TransResultStatus.SUCCESS)
                            .originData(fileStr)
                            .build();
                    objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
                }
            } else {
                log.info("阳光还款对账文件资方入账失败记录:{}", JSONObject.toJSONString(fileStr));
            }
            log.info("阳光还款对账文件解析结果:{}", JSONObject.toJSONString(objects));
            return objects;
        } catch (Exception e) {
            log.warn("解析阳光消金还款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析阳光消金对账文件内容失败：%s", fileStr));
        }
    }

    private void splitSettlePlan(List<JSONObject> objects, StageOrder order, String stageNo, String repayDate, BigDecimal repayAmt, String fileStr) {
        String stageOrderNo = order.getStageOrderNo();
        Integer integer = Integer.valueOf(stageNo);
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, integer);
        List<StagePlan> stagePlans = querySettlePlans(stageOrderNo, stagePlan.getHbRepaidTime());
        BigDecimal principal = BigDecimal.ZERO;
        for (int i = 0; i < stagePlans.size(); i++) {
            StagePlan plan = stagePlans.get(i);
            RepayReconInfo param = RepayReconInfo.builder()
                    .transId(order.getLoanReceiptNo())
                    .reconType(ReconType.REPAY.name())
                    .stage(String.valueOf(plan.getStageNo()))
                    .transDate(repayDate)
                    .totalAmount(integer.equals(plan.getStageNo()) ? repayAmt.subtract(principal) : new BigDecimal(plan.getPrincipal()))
                    .actualRepaidPrincipal(plan.getPrincipal())
                    .actualRepaidInterest(integer.equals(plan.getStageNo()) ? (repayAmt.subtract(principal).subtract(new BigDecimal(plan.getPrincipal()))).intValue() : 0)
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(fileStr)
                    .build();
            principal = principal.add(new BigDecimal(plan.getPrincipal()));
            objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
        }
    }

    private List<StagePlan> querySettlePlans(String stageOrderNo, Date hbRepayDate) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrderNo)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andHbRepaidTimeBetween(new DateTime(hbRepayDate).withTimeAtStartOfDay().toDate(),
                        new DateTime(hbRepayDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate()).andIsMarginIsNull()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("stage_no desc");
        return stagePlanMapper.selectByExample(stagePlanExample);
    }
}
