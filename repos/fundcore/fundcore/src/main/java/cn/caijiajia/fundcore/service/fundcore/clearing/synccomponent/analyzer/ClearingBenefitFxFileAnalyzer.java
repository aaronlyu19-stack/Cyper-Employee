package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer;

import cn.caijiajia.fundcore.bo.clearing.ClearingFileComponentChangeBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanActualAmountItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingFileHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author 陈哲
 * @create 2022/5/09
 * @desc 二清还款计划文件 解析器
 **/
@Slf4j
@Component
public class ClearingBenefitFxFileAnalyzer {

    @Autowired
    private ClearingFileHelper clearingFileHelper;
    @Autowired
    private ClearingConfigs clearingConfigs;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected RepayPlanService repayPlanService;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankgatewayBucket;

    private final static String FILE_SEPARATOR = System.getProperty("file.separator");
    private final static String CONTENT_SEPARATOR = "|";

    public List<ClearingFileComponentChangeBo> readFileAndAnalyze(ClearingSyncComponentBo clearingSyncComponentBo) {
        try {
            List<String> contentList = listContent(clearingSyncComponentBo);
            return analyze(contentList);
        } catch (Exception e) {
            log.warn("二清罚息文件获取异常,{}", JSON.toJSONString(clearingSyncComponentBo), e);
            throw e;
        }

    }

    private List<ClearingFileComponentChangeBo> analyze(List<String> contentList) {
        List<ClearingFileComponentChangeBo> bos = new ArrayList<>();
        for (String content : contentList) {
            if (StringUtils.isEmpty(content)) {
                continue;
            }
            List<String> lineContent = Lists.newArrayList(Splitter.on(CONTENT_SEPARATOR).split(content));
            ClearingFileComponentChangeBo changeBo = setClearingComponentChangeBo(lineContent);

            StageOrder stageOrder = stageOrderService.getStageOrderByLoanReceiptNo(changeBo.getLoanNo());
            stageOrder = stageOrder != null ? stageOrder : stageOrderService.getStageOrderByTransSerial(changeBo.getLoanNo());
            if (Objects.isNull(stageOrder)) {
                continue;
            }
            RepayPlanItemBo currRepayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), Integer.parseInt(changeBo.getStageNo()));
            int duePrincipal = currRepayPlan.getDuePrincipal();
            RepayPlanAmountItemBo dueAmountItem = changeBo.getDueAmountItem();
            if (Optional.ofNullable(dueAmountItem.getPrincipal()).orElse(0) > duePrincipal && currRepayPlan.getStageNo() < currRepayPlan.getTotalStage()) {
                bos.addAll(fillRepayReconInfo(changeBo, currRepayPlan));
                continue;
            }
            bos.add(changeBo);
        }
        return bos;
    }

    private ClearingFileComponentChangeBo setClearingComponentChangeBo(List<String> lineContent) {
        ClearingFileComponentChangeBo bo = new ClearingFileComponentChangeBo();
        bo.setLoanNo(lineContent.get(0));
        bo.setStageNo(lineContent.get(2));
        bo.setFundRepaidTime(lineContent.get(5));
        bo.setFundStatus(lineContent.get(3));
        bo.setDueAmountItem(RepayPlanAmountItemBo.builder().principal(convert(lineContent.get(8)))
                .interest(convert(lineContent.get(9))).charge(convert(lineContent.get(13)))
                .fee(convert(lineContent.get(10))).breachOverdue(convert(lineContent.get(16)))
                .breachEarlySettle(convert(lineContent.get(17)))
                .penalty(convert(lineContent.get(12))).build());
        bo.setActualAmountItem(RepayPlanActualAmountItemBo.builder()
                .actualRepaidPrincipal(convert(lineContent.get(19)))
                .actualRepaidInterest(convert(lineContent.get(20)))
                .actualRepaidCharge(convert(lineContent.get(24)))
                .actualRepaidFee(convert(lineContent.get(21)))
                .actualRepaidBreachOverdue(convert(lineContent.get(27)))
                .actualRepaidBreachEarlySettle(convert(lineContent.get(28)))
                .actualRepaidPenalty(convert(lineContent.get(23))).build());
        return bo;
    }

    public Integer convert(String str) {
        return StringUtils.isEmpty(str) ? null : Integer.parseInt(str);
    }

    /**
     * 对缩期的还款计划，对对其数据进行模拟处理
     * 如 3期还款计划，只给了一期的数据，则对其剩余两期的数据进行模拟处理
     *
     * @param bo
     * @param currRepayPlan
     * @return
     */
    private List<ClearingFileComponentChangeBo> fillRepayReconInfo(ClearingFileComponentChangeBo bo, RepayPlanItemBo currRepayPlan) {

        List<ClearingFileComponentChangeBo> clearingFileComponentChangeBoList = new ArrayList<>();

        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(currRepayPlan.getStageOrderNo(), currRepayPlan.getFund());
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            log.warn("获取不到对应的还款计划");
            return clearingFileComponentChangeBoList;
        }
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));

        for (int stageNo = currRepayPlan.getStageNo(); stageNo < currRepayPlan.getTotalStage() + 1; stageNo++) {
            if (!repayPlanItemBoMap.containsKey(stageNo)) {
                continue;
            }
            RepayPlanItemBo repayPlanItemBo = repayPlanItemBoMap.get(stageNo);
            if (stageNo == currRepayPlan.getStageNo()) {

                RepayPlanAmountItemBo dueAmountItem = bo.getDueAmountItem();
                Optional.ofNullable(dueAmountItem).ifPresent(amountItemBo
                        -> amountItemBo.setPrincipal(currRepayPlan.getDuePrincipal()));
                bo.setDueAmountItem(dueAmountItem);
                RepayPlanActualAmountItemBo repayPlanActualAmountItemBo = bo.getActualAmountItem();
                Optional.ofNullable(repayPlanActualAmountItemBo).ifPresent(
                        actualAmountItemBo -> actualAmountItemBo.setActualRepaidPrincipal(currRepayPlan.getDuePrincipal())
                );
                bo.setActualAmountItem(repayPlanActualAmountItemBo);
                clearingFileComponentChangeBoList.add(bo);
                continue;
            }

            ClearingFileComponentChangeBo clearingFileComponentChangeBo = new ClearingFileComponentChangeBo();
            clearingFileComponentChangeBo.setLoanNo(bo.getLoanNo());
            clearingFileComponentChangeBo.setStageNo(repayPlanItemBo.getStageNo().toString());
            clearingFileComponentChangeBo.setFundStatus(bo.getFundStatus());
            clearingFileComponentChangeBo.setFundRepaidTime(bo.getFundRepaidTime());
            clearingFileComponentChangeBo.setDueAmountItem(RepayPlanAmountItemBo.builder().principal(repayPlanItemBo.getDuePrincipal()).build());
            clearingFileComponentChangeBo.setActualAmountItem(RepayPlanActualAmountItemBo.builder().actualRepaidPrincipal(repayPlanItemBo.getDuePrincipal()).build());
            clearingFileComponentChangeBoList.add(clearingFileComponentChangeBo);
        }
        return clearingFileComponentChangeBoList;
    }

    private List<String> listContent(ClearingSyncComponentBo clearingSyncComponentBo) {
        String bank = clearingSyncComponentBo.getBank();
        String syncDate = clearingSyncComponentBo.getSyncDate();
        String path;
        path = String.join(FILE_SEPARATOR, "Reconciliation_" + bank, "standardPlan", syncDate);
        return clearingFileHelper.readFile(bankgatewayBucket, path);
    }
}