package cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.AbstractRepayResultAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.bo.StageOrder;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 众邦银行回购对账文件解析
 *
 * 1	合作渠道放款请求流水号	VA(64)
 * 2	借据号	            VA(16)
 * 3	本次代偿总额	        N(17,2)
 * 4	本次代偿本金	        N(17,2)
 * 5	本次代偿利息	        N(17,2)
 * 6	本次代偿复利	        N(17,2)
 * 7	本次代偿罚息	        N(17,2)
 * 8	借款日期	            VA(8)		yyyyMMdd
 * 9	本次回购结果	        VA(1)		0-回购成功  1-回购失败
 * 10	本次回购描述	        VA(300)
 * 11	结算账户	            VA(50)
 * 12	结算账户扣款金额	    N(17,2)
 * 13	保证金账户	        VA(50)
 * 14	保证金账户扣款金额	    N(17,2)
 * 15	代偿标识	            VA(1)		0- 主动代偿 1-自动代偿 2—人工代偿
 * 16	回购原因	            VA(50)
 */
@Slf4j
@Service(value = "zbbankCompensatoryAnalysisService")
public class ZbbankCompensatoryAnalysisService extends AbstractRepayResultAnalysisService implements IAnalysisService {

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StagePlanMapper stagePlanMapper;

    private static final String split = "|";
    private static final BigDecimal HUNDRED = new BigDecimal(100);
    private static final String FAIL = "1";

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    log.info("众邦银行代偿对账行内容：{}", str);
                    List<String> context = Lists.newArrayList(Splitter.on(split).split(str));
                    // 代偿状态： S：成功  F：失败
                    if (Objects.equals(context.get(8), FAIL)) {
                        continue;
                    }
                    StageOrder stageOrder = stageOrderAdapterService.getStageOrderLoanReceiptNo(context.get(1));
                    if (Objects.isNull(stageOrder)){
                        continue;
                    }
                    //代偿日期
                    String transDt = DateUtils.dateToString(DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate(), DateStyle.YYYY_MM_DD);
                    RepayReconInfo marginReconInfo = RepayReconInfo.builder()
                            .originData(str)
                            .transStatus(TransResultStatus.SUCCESS)
                            .transDate(transDt)
                            .transId(context.get(1))
                            //开始回购的期次
                            .stage(getBuyBackStartStage(stageOrder))
                            .reconType(ReconType.MARGIN.toString())
                            //总金额
                            .totalAmount(new BigDecimal(context.get(2)).multiply(HUNDRED))
                            //实还本金
                            .actualRepaidPrincipal(new BigDecimal(context.get(3)).multiply(HUNDRED).intValue())
                            //实还利息
                            .actualRepaidInterest(new BigDecimal(context.get(4)).multiply(HUNDRED).intValue())
                            //实还罚息
                            .actualRepaidPenalty(new BigDecimal(context.get(5)).multiply(HUNDRED).intValue()
                                    + new BigDecimal(context.get(6)).multiply(HUNDRED).intValue())
                            .build();

                    List<JSONObject> jsonObjects = splitAheadPlanRecon(stageOrder.getStageOrderNo(), marginReconInfo, stageOrder);
                    log.info("订单{}处理回购数据：{}", stageOrder.getStageOrderNo(), JSON.toJSONString(jsonObjects));
                    list.addAll(jsonObjects);
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("众邦银行代偿对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }


    private String getBuyBackStartStage(StageOrder stageOrder) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name());

        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        if (!CollectionUtils.isEmpty(stagePlans)){
            StagePlan stagePlan = stagePlans.stream().min(Comparator.comparingInt(StagePlan::getStageNo)).get();
            return stagePlan.getStageNo().toString();
        }
        return null;
    }

    protected List<JSONObject> splitAheadPlanRecon(String stageOrderNo, RepayReconInfo repayReconInfo, StageOrder stageOrder) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();

        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, IntStream.rangeClosed(Integer.parseInt(repayReconInfo.getStage()),
                stageOrder.getTotalStage()).boxed().collect(Collectors.toList()));
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        for (StagePlan stagePlan : stagePlans){
            // 对账总金额
            BigDecimal totalAmount = repayReconInfo.getTotalAmount();
            //每一期的本金，不变
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            // 当前期次号不等于结清开始期次，则利息，罚息，担保费都是0
            // 利息，罚息，担保费都落在首期上
            if (!StringUtils.equals(stagePlan.getStageNo().toString(), repayReconInfo.getStage())) {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle)
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(0)
                        .actualRepaidPenalty(0)
                        .actualRepaidCharge(0) //担保费
                        .actualLabel(ClearingRepayLabelEnum.BUYBACK.getCode())
                        .build();
                repayReconInfos.add(reconInfo);
                // 剩余还款总金额
                repayReconInfo.setTotalAmount(totalAmount.subtract(principle));
            } else {
                RepayReconInfo lastRepayReconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(repayReconInfo.getTotalAmount())
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(repayReconInfo.getActualRepaidInterest())
                        .actualRepaidPenalty(repayReconInfo.getActualRepaidPenalty())
                        .actualRepaidCharge(repayReconInfo.getActualRepaidCharge()) //担保费
                        .actualLabel(ClearingRepayLabelEnum.BUYBACK.getCode())
                        .build();
                repayReconInfos.add(lastRepayReconInfo);
            }
        }

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }
}
