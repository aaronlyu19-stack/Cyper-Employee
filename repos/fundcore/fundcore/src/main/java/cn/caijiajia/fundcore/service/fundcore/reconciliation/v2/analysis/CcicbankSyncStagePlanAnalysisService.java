package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.stageplan.ReconStagePlanBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.AmountUtil;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CcicbankSyncStagePlanAnalysisService implements IAnalysisProcessService {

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
                    list.add(parseLine(str));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    public JSONObject parseLine(String str) {
        String[] context = str.split("\\|");

        //应还
        List<BankStagePlanBo.BalanceItem> components = new ArrayList<>();
        //本金
        components.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.PRINCIPAL.name()).amount(AmountUtil.yuanToFen(context[10])).build());
        //利息
        components.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.FEE.name()).amount(AmountUtil.yuanToFen(context[11])).build());
        //罚息
        components.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.INTEREST.name()).amount(AmountUtil.yuanToFen(context[12])).build());
        //复利
        components.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.COMPOUND_INTEREST.name()).amount(AmountUtil.yuanToFen(context[13])).build());
        //保费
        components.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.WARRANTY_FEE.name()).amount(AmountUtil.yuanToFen(context[14])).build());
        //滞纳金
        components.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.LATE_FEE.name()).amount(AmountUtil.yuanToFen(context[15])).build());


        //已还
        List<BankStagePlanBo.BalanceItem> realComponents = new ArrayList<>();
        //本金
        realComponents.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.PRINCIPAL.name()).amount(AmountUtil.yuanToFen(context[16])).build());
        //利息
        realComponents.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.FEE.name()).amount(AmountUtil.yuanToFen(context[17])).build());
        //罚息
        realComponents.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.INTEREST.name()).amount(AmountUtil.yuanToFen(context[18])).build());
        //复利
        realComponents.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.COMPOUND_INTEREST.name()).amount(AmountUtil.yuanToFen(context[19])).build());
        //保费
        realComponents.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.WARRANTY_FEE.name()).amount(AmountUtil.yuanToFen(context[20])).build());
        //滞纳金
        realComponents.add(BankStagePlanBo.BalanceItem.builder().type(ComponentsEnum.LATE_FEE.name()).amount(AmountUtil.yuanToFen(context[21])).build());

        int totalAmount = AmountUtil.yuanToFen(context[9]);
        int oweAmount = AmountUtil.yuanToFen(context[8]);
        int realAmount = totalAmount - oweAmount;


        ReconStagePlanBo planBo = ReconStagePlanBo.builder()
                .loanNo(context[0])
                .currentStatus(BankPlanStatusEnum.valueOf(convertStatus(context[1], context[7])))
                .stageNo(StringUtils.isNotBlank(context[2]) ? Integer.parseInt(context[2]) : 0)
                .repayDate(StringUtils.isNotBlank(context[3]) ? DateFormatUtil.parse(DateFormatUtil.DF_YMD, context[3]) : null)
                .realRepayDate(StringUtils.isNotBlank(context[4]) ? DateFormatUtil.parse(DateFormatUtil.DF_YMD, context[4]) : new Date())
                .principal(AmountUtil.yuanToFen(context[10]))
                .totalAmount(totalAmount)
                .oweAmount(oweAmount)
                .isClaim(StringUtils.isNotBlank(context[5]))
                .claimDate(StringUtils.isNotBlank(context[5]) ? DateFormatUtil.parse(DateFormatUtil.DF_YMD, context[5]) : null)
                .realAmount(realAmount)
                .components(components)
                .realComponents(realComponents)
                .build();

        return JSONObject.parseObject(JSONObject.toJSONString(planBo));
    }


    @Override
    public void process(JSONObject jsonObject) {
        ReconStagePlanBo planBo = jsonObject.toJavaObject(ReconStagePlanBo.class);

        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(planBo.getLoanNo());
        if (order == null) {
            log.info("大地保险同步期供订单不存在,loanNo={}", planBo.getLoanNo());
            return;
        }
        if (planBo.getStageNo() == 0) {
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
            List<Integer> minStageNo = stagePlanList.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.name())).map(StagePlan::getStageNo).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(minStageNo)) {
                planBo.setStageNo(minStageNo.stream().min(Integer::compareTo).get());
            } else {
                Integer ClamStageNo = stagePlanList.stream().filter(stagePlan -> CLAIM.equals(stagePlan.getFundPreStatus())).map(StagePlan::getStageNo).findFirst().get();
                planBo.setStageNo(ClamStageNo);
            }
        }
        List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(Collections.singletonList(planBo.getStageNo()), order.getStageOrderNo());
        if (CollectionUtils.isNotEmpty(stagePlans)) {

            StagePlan oldPlan = stagePlans.get(0);
            StagePlan newPlan = new StagePlan();


            newPlan.setId(oldPlan.getId());
            //总金额
            newPlan.setTotalAmount(planBo.getTotalAmount());
            newPlan.setPrincipal(planBo.getPrincipal());
            //保存分期成分
            newPlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                    .components(planBo.getComponents())
                    .realComponents(planBo.getRealComponents())
                    .build()));
            newPlan.setInterest(planBo.getComponents().stream().filter(balanceItem -> ComponentsEnum.FEE.name().equals(balanceItem.getType())).map(BankStagePlanBo.BalanceItem::getAmount).findFirst().orElse(0));

            //分期payOff 后更新状态
            if (StagePlanStatusEnum.PAY_OFF.name().equals(planBo.getCurrentStatus().name())) {

                newPlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                newPlan.setActualAmount(planBo.getRealAmount());
                newPlan.setFundRepaidTime(planBo.getRealRepayDate());
                newPlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                newPlan.setHbRepaidTime(planBo.getRealRepayDate());
                if (isSettle(order, planBo)) {
                    //更新订单
                    stageOrderService.updateOrderStatusToPayOff(order.getStageOrderNo(), planBo.getRealRepayDate());
                    //结清后缩期
                    shrinkStageHandle(order, planBo, true);
                }
            }

            //理赔后缩期
            if (!CLAIM.equals(oldPlan.getFundPreStatus()) && planBo.getIsClaim()) {
                newPlan.setFundPreStatus(CLAIM);
                newPlan.setFundRepaidTime(planBo.getClaimDate());
                shrinkStageHandle(order, planBo, false);
            }
            stagePlanService.updateStagePlanSelective(newPlan);
        }
    }


    private String convertStatus(String code, String type) {
        if ("1".equals(code) || ("4".equals(code) && "1".equals(type))) {
            return BankPlanStatusEnum.PAY_OFF.name();
        } else if ("2".equals(code)) {
            return BankPlanStatusEnum.OVERDUE.name();
        }
        return BankPlanStatusEnum.LENDING.name();

    }


    /**
     * 缩期处理
     *
     * @param order
     * @param planBo
     */
    private void shrinkStageHandle(StageOrder order, ReconStagePlanBo planBo, boolean settle) {
        if (order.getTotalStage() > planBo.getStageNo()) {
            StagePlan newPlan = new StagePlan();
            newPlan.setPrincipal(0);
            newPlan.setInterest(0);
            newPlan.setTotalAmount(0);
            newPlan.setActualAmount(0);
            newPlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            newPlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
            if (settle) {
                newPlan.setFundRepaidTime(planBo.getRealRepayDate());
                newPlan.setHbRepaidTime(newPlan.getFundRepaidTime());
            } else {
                newPlan.setFundRepaidTime(planBo.getClaimDate());
                newPlan.setHbRepaidTime(planBo.getClaimDate());
            }
            newPlan.setExtraParam("{}");

            stagePlanService.updatePlanGtStageNo(order.getStageOrderNo(), planBo.getStageNo(), newPlan);
        }

    }


    /**
     * 根据总本金算该期是否是结清
     *
     * @param order
     * @param planBo
     * @return
     */
    private boolean isSettle(StageOrder order, ReconStagePlanBo planBo) {
        //本金
        Integer principal = planBo.getRealComponents().stream().filter(balanceItem -> ComponentsEnum.PRINCIPAL.name().equals(balanceItem.getType())).map(BankStagePlanBo.BalanceItem::getAmount).findFirst().orElse(0);
        List<StagePlan> plans = stagePlanService.getStagePlanLessStageNo(order.getStageOrderNo(), planBo.getStageNo());
        int sum = plans.stream().mapToInt(StagePlan::getPrincipal).sum();
        return order.getAmount() <= sum + principal;
    }

}
