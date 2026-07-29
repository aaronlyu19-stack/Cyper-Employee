package cn.caijiajia.fundcore.service.fundcore.common;


import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.RepayDaySetOfMonthEndConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.RepayPlanModule;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayDayTypeEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingLendTransContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimaps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.util.LogMonitorUtil.FUND_REPAY_PLAN_DAY_NOT_CONFIG_BIZ_KEY;

@Service
@Slf4j
public class StagePlanService extends BaseDbService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private StageService stageService;

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ConfigsService configsService;


    /**
     * 更新还款计划的资方还款状态
     *
     * @param orderNo
     * @param stageNo
     */
    public void updateStagePlanFundStatusPayOff(String orderNo, Integer stageNo, boolean repayFlag) {
        updateStagePlanFundStatusPayOff(orderNo, stageNo, null, repayFlag);
    }

    /**
     * 更新还款计划的资方还款状态，指定还款日期
     *
     * @param orderNo
     * @param stageNo
     * @param payoffDt
     * @param repayFlag 表示是否是全部还款或者部分还款，全部还款为true
     */
    public void updateStagePlanFundStatusPayOff(String orderNo, Integer stageNo, Date payoffDt, boolean repayFlag) {
        List<LoanIncomeInfoLog> loanIncomeInfoLogs = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(orderNo, stageNo);
        StagePlan updatePlan = new StagePlan();
        updatePlan.setActualAmount(loanIncomeInfoLogs.stream().mapToInt(LoanIncomeInfoLog::getAmount).sum());
        if (repayFlag) {
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        }
        updatePlan.setFundRepaidTime(payoffDt == null ? new Date() : payoffDt);
        StagePlanExample example = new StagePlanExample();
        initStagePlanExampleCriteria().apply(example).andStageOrderNoEqualTo(orderNo)
                .andStageNoEqualTo(stageNo);
        stagePlanMapper.updateByExampleSelective(updatePlan, example);
    }


    public StagePlanExample getStageplanExampleByOrderNo(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo);
        return stagePlanExample;
    }

    public StagePlanExample getStageplanExampleByStatusAndIsMargin(String fundStatus, String hbStatus, Boolean isMargin) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andFundStatusEqualTo(fundStatus).andHbStatusEqualTo(hbStatus).andIsMarginEqualTo(isMargin);
        stagePlanExample.setOrderByClause("stage_no asc");
        return stagePlanExample;
    }

    public StagePlanExample getStagePlanExampleByPlanrNo(String stagePlanNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStagePlanNoEqualTo(stagePlanNo);
        return stagePlanExample;
    }

    private StagePlanExample getStagePlanExampleByOrderNoAndPlanNo(String stageOrderNo, String stagePlanNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo).andStagePlanNoEqualTo(stagePlanNo);
        return stagePlanExample;
    }

    public StagePlan getStagePlanByLoanReceiptNo(String loanReceiptNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanReceiptNo);
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andStageNoEqualTo(stageNo);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return null;
        } else {
            return stagePlans.get(0);
        }

    }

    /**
     * 根据订单号查询还款计划列表
     *
     * @param stageOrderNo
     * @return
     */
    public List<StagePlan> listStagePlanByStageNoAsc(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo);
        stagePlanExample.setOrderByClause("stage_no");
        return stagePlanMapper.selectByExample(stagePlanExample);
    }


    /**
     * 根据订单及分期编号列表获取分期计划信息
     *
     * @param stageOrderNo 非空
     * @param stageNoList
     * @return
     */
    public List<StagePlan> getStagePlans(String stageOrderNo, List<Integer> stageNoList) {
        if (StringUtils.isEmpty(stageOrderNo) || CollectionUtils.isEmpty(stageNoList)) {
            return Lists.newArrayList();
        }
        // 获取基础数据
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNoThrowError(stageOrderNo);
        List<StagePlan> stagePlanList = queryStagePlansFromDb(stageOrderNo, stageNoList);
        // 业务规则处理（担保费相关）
        stagePlanList = processWarrantyFeeIfNeeded(stageOrderNo, stageOrder.getFund(), stagePlanList, stageNoList);
        // 补充字段信息（关联订单属性）
        fillStagePlanExtraInfo(stagePlanList, stageOrder);

        return stagePlanList;
    }


    /**
     * 纯数据库查询：根据订单号和分期列表查询分期计划
     */
    private List<StagePlan> queryStagePlansFromDb(String stageOrderNo, List<Integer> stageNoList) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        StagePlanExample.Criteria criteria = initStagePlanExampleCriteria().apply(stagePlanExample);
        criteria.andStageOrderNoEqualTo(stageOrderNo);
        if (!CollectionUtils.isEmpty(stageNoList)) {
            criteria.andStageNoIn(stageNoList);
        }
        stagePlanExample.setOrderByClause("stage_no");
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    /**
     * 条件性处理担保费逻辑（抽离跨领域业务）
     */
    private List<StagePlan> processWarrantyFeeIfNeeded(String stageOrderNo, String fund,
                                                       List<StagePlan> originalPlans, List<Integer> stageNoList) {
        // 仅当配置命中时才处理担保费
        if (isNeedProcessWarrantyFee(fund)) {
            // 重新查询带BLOB的计划
            StagePlanExample example = buildStagePlanExample(stageOrderNo, stageNoList);
            List<StagePlan> blobPlans = stagePlanMapper.selectByExampleWithBLOBs(example);
            // 处理担保费
            dealWarrantyFee(stageOrderNo, fund, false, blobPlans);
            return blobPlans;
        }
        return originalPlans;
    }

    /**
     * 判断是否需要处理担保费逻辑
     */
    private boolean isNeedProcessWarrantyFee(String fund) {
        return configs.getBankAssetidList().containsKey(CommonConstant.GUARANTEE_FEE_SAVE_STAGE_PlAN)
                && configs.getBankAssetidList().get(CommonConstant.GUARANTEE_FEE_SAVE_STAGE_PlAN).contains(fund);
    }

    /**
     * 构建分期计划查询条件（复用逻辑）
     */
    private StagePlanExample buildStagePlanExample(String stageOrderNo, List<Integer> stageNoList) {
        StagePlanExample example = new StagePlanExample();
        StagePlanExample.Criteria criteria = initStagePlanExampleCriteria().apply(example);
        criteria.andStageOrderNoEqualTo(stageOrderNo);
        if (!CollectionUtils.isEmpty(stageNoList)) {
            criteria.andStageNoIn(stageNoList);
        }
        example.setOrderByClause("stage_no");
        return example;
    }

    /**
     * 补充分期计划的额外信息（如贷款凭证号）
     */
    private void fillStagePlanExtraInfo(List<StagePlan> stagePlanList, StageOrder stageOrder) {
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return;
        }
        stagePlanList.forEach(plan -> plan.setLoanReceiptNo(stageOrder.getLoanReceiptNo()));
    }

    /**
     * 根据订单及分期编号获取分期计划信息
     *
     * @param stageOrderNo 非空
     * @param stageNo      非空
     * @return
     */
    public StagePlan getStagePlan(String stageOrderNo, Integer stageNo) {
        if (StringUtils.isEmpty(stageOrderNo) || (null == stageNo)) {
            return null;
        }

        List<Integer> stageNoList = Lists.newArrayList();
        stageNoList.add(stageNo);

        List<StagePlan> stagePlanList = getStagePlans(stageOrderNo, stageNoList);
        return CollectionUtils.isEmpty(stagePlanList) ? null : stagePlanList.get(0);
    }


    public StagePlan getStagePlanByStagePlanNo(String stagePlanNo) {
        if (StringUtils.isEmpty(stagePlanNo)) {
            return null;
        }
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(getStagePlanExampleByPlanrNo(stagePlanNo));

        return CollectionUtils.isEmpty(stagePlans) ? null : stagePlans.get(0);
    }

    public List<StagePlan> getStagePlanLessStageNo(String stageOrderNo, Integer stageNo) {
        List<StagePlan> stagePlanByStageOrderNo = getStagePlanByStageOrderNo(stageOrderNo);
        return Lists.newArrayList(stagePlanByStageOrderNo.stream().filter(stagePlan -> stagePlan.getStageNo().compareTo(stageNo) < 0).iterator());
    }


    @Transactional(rollbackFor = Exception.class)
    public void insertStagePlanSelective(List<StagePlan> batchStagePlan) {
        stagePlanMapper.batchSyncInsert(batchStagePlan);
    }

    public List<StagePlan> getStagePlanByExample(StagePlanExample example) {
        return stagePlanMapper.selectByExample(example);
    }

    public List<StagePlan> getStagePlanByStageOrderNo(String stageOrderNo) {
        if (StringUtils.isBlank(stageOrderNo)) {
            return Lists.newArrayList();
        }
        StagePlanExample stagePlanExampleByOrderNo = getStageplanExampleByOrderNo(stageOrderNo);
        return stagePlanMapper.selectByExample(stagePlanExampleByOrderNo);
    }

    public List<StagePlan> getStagePlanByStatusAndIsMargin(String fundStatus, String hbStatus, Boolean isMargin) {
        StagePlanExample stagePlanExampleByOrderNo = getStageplanExampleByStatusAndIsMargin(fundStatus, hbStatus, isMargin);
        return stagePlanMapper.selectByExample(stagePlanExampleByOrderNo);
    }

    public List<StagePlan> getStagePlanByStageOrderNoAndStagePlanNo(String stageOrderNo, String stagePlanNo) {
        if (StringUtils.isBlank(stageOrderNo)) {
            return Lists.newArrayList();
        }
        StagePlanExample stagePlanExampleByOrderNo = getStagePlanExampleByOrderNoAndPlanNo(stageOrderNo, stagePlanNo);
        return stagePlanMapper.selectByExample(stagePlanExampleByOrderNo);
    }

    public void updateStagePlanSelective(StagePlan stagePlan) {
        stagePlanMapper.updateByPrimaryKeySelective(stagePlan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanSelective(StagePlan stagePlan, StagePlanExample stagePlanExample) {
        stagePlanMapper.updateByExampleSelective(stagePlan, stagePlanExample);
    }

    public void updateNotSelective(StagePlan stagePlan, StagePlanExample stagePlanExample) {
        initStagePlanExampleCriteria().apply(stagePlanExample);
        stagePlanMapper.updateByExampleWithBLOBs(stagePlan, stagePlanExample);
    }

    public List<StagePlan> getStagePlans(List<RepayReq.StagePlanBo> stagePlanBos) {
        ImmutableListMultimap<String, RepayReq.StagePlanBo> index = Multimaps.index(stagePlanBos, RepayReq.StagePlanBo::getStageOrderNo);
        if (index.keySet().size() != 1) {
            throw new CjjServerException(ErrorResponse.REPAY_INFO_ERR_CODE, ErrorResponse.REPAY_INFO_ERR_MSG + JSONObject.toJSONString(stagePlanBos));
        }
        return getStagePlans(stagePlanBos.get(0).getStageOrderNo(), Lists.transform(stagePlanBos, RepayReq.StagePlanBo::getStage));
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateByExampleSelective(StagePlan record, StagePlanExample example) {
        return stagePlanMapper.updateByExampleSelective(record, example);
    }

    /**
     * 还款计划资方状态是否已结清
     *
     * @param orderNo
     * @param stageNos
     * @return
     */
    public boolean isStagePlanFundPayOff(String orderNo, List<Integer> stageNos) {
        StagePlanExample example = new StagePlanExample();
        initStagePlanExampleCriteria().apply(example).andStageOrderNoEqualTo(orderNo)
                .andStageNoIn(stageNos)
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString());
        int size = stagePlanMapper.countByExample(example);
        return size == stageNos.size();
    }

    public List<StagePlan> getStagePlansByOrderNoAndStageNo(List<RepayReq.StagePlanBo> stagePlanBos) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stagePlanBos.get(0).getStageOrderNo())
                .andStageNoIn(Lists.transform(stagePlanBos, RepayReq.StagePlanBo::getStage));
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
        return stagePlans;
    }

    public List<StagePlan> getStagePlansByOrderNoAndStageNo(List<Integer> stageNos, String orderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo)
                .andStageNoIn(stageNos);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
        return stagePlans;
    }

    // 是否逾期
    public boolean isOverdue(StagePlan stagePlan) {
        Date currentDate = DateUtils.getStartTimeOfDay(new Date());
        return DateTimeComparator.getInstance().compare(currentDate, stagePlan.getRepayDate()) > 0;
    }

    // 是否逾期且超过宽限期
    public boolean isOverdueAfterGracePeriod(StagePlan stagePlan, Integer graceDay) {
        Date currentDate = DateUtils.getStartTimeOfDay(new Date());
        Date compareDate = DateUtils.addDay(stagePlan.getRepayDate(), graceDay);
        return DateTimeComparator.getInstance().compare(currentDate, compareDate) > 0;
    }


    // 是否逾期-还款后
    public boolean isOverdueAfterRepay(StagePlan stagePlan) {
        Date currentDate = DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime());
        return DateTimeComparator.getInstance().compare(currentDate, stagePlan.getRepayDate()) > 0;
    }

    // 是否提前还款
    public boolean isRepayAdvance(StagePlan stagePlan) {
        Date currentDate = DateUtils.getStartTimeOfDay(new Date());
        return DateTimeComparator.getInstance().compare(currentDate, stagePlan.getRepayDate()) < 0;
    }

    // 是否提前还款
    public boolean isRepayAdvance(StagePlan stagePlan, String bank) {
        if (configs.getCustomerRepayDayConf() != null && configs.getCustomerRepayDayConf().get(bank) != null) {
            Date currentDate = DateUtils.getStartTimeOfDay(new Date());
            return DateTimeComparator.getInstance().compare(currentDate,
                    DateUtils.getStartTimeOfDay(
                            new DateTime(stagePlan.getRepayDate()).minusDays(configs.getCustomerRepayDayConf().get(bank)).toDate()
                    )
            ) < 0;
        } else {
            return isRepayAdvance(stagePlan);
        }
    }

    // 是否还款日结清
    public boolean isDueRepay(List<StagePlan> stagePlans) {
        for (StagePlan stagePlan : stagePlans) {
            Date currentDate = DateUtils.getStartTimeOfDay(new Date());
            if (DateTimeComparator.getInstance().compare(currentDate, stagePlan.getRepayDate()) == 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * 是否提前结清
     *
     * @param stagePlans
     * @return
     */
    public boolean settleAdvance(List<StagePlan> stagePlans) {
        StagePlan lastStagePlan = stagePlans.get(stagePlans.size() - 1);
        return lastStagePlan.getStageNo().equals(stagePlans.get(0).getTotalStage()) &&
                isRepayAdvance(lastStagePlan);
    }

    /**
     * 是否提前结清
     *
     * @param stagePlans
     * @return
     */
    public boolean settleAdvance(List<StagePlan> stagePlans, String bank) {
        StagePlan lastStagePlan = stagePlans.get(stagePlans.size() - 1);
        return lastStagePlan.getStageNo().equals(stagePlans.get(0).getTotalStage()) &&
                isRepayAdvance(lastStagePlan, bank);
    }

    /**
     * 是否提前还款-还款后判断
     *
     * @param stagePlan
     * @return
     */
    public boolean isRepayAdvanceAfterRepay(StagePlan stagePlan) {
        return stagePlan.getFundRepaidTime().before(stagePlan.getRepayDate());
    }

    /**
     * 是否提前结清-还款后判断
     *
     * @param stagePlans
     * @return
     */
    public boolean settleAdvanceAfterRepayByHb(List<StagePlan> stagePlans) {
        StagePlan lastStagePlan = stagePlans.get(stagePlans.size() - 1);
        return lastStagePlan.getStageNo().equals(stagePlans.get(0).getTotalStage()) &&
                isRepayAdvanceAfterRepayByHb(lastStagePlan);
    }

    public boolean isRepayAdvanceAfterRepayByHb(StagePlan stagePlan) {
        return stagePlan.getHbRepaidTime().before(stagePlan.getRepayDate());
    }

    public List<StagePlan> selectEarltSettlePlans(String orderNo, Integer beginStage, Integer endStage) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo).andStageNoBetween(beginStage, endStage);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public List<StagePlan> listByStageScopeOrdered(String orderNo, Integer beginStage, Integer endStage) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo).andStageNoBetween(beginStage, endStage);
        stagePlanExample.setOrderByClause("stage_no desc");
        return this.stagePlanMapper.selectByExample(stagePlanExample);
    }

    // 还款更新stagePlan
    public void updateStagePlanByRepay(List<StagePlan> stagePlans, RepayTransBo repayTransBo) {
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
        int beginStage = stagePlans.get(0).getStageNo();
        Integer totalInterest = MoneyUtil.yuan2Fen(repayTransBo.getRepayTrialResp().getInterest());
        // 罚息
        Integer fee = MoneyUtil.yuan2Fen(repayTransBo.getRepayTrialResp().getTrialAmount())
                - MoneyUtil.yuan2Fen(repayTransBo.getRepayTrialResp().getPrincipal()) - MoneyUtil.yuan2Fen(repayTransBo.getRepayTrialResp().getInterest());
        fee = fee < 0 ? 0 : fee;
        for (StagePlan stagePlan : stagePlans) {
            if (!StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
                StagePlan updatePlan = new StagePlan();
                updatePlan.setId(stagePlan.getId());
                if (repayTransBo.getResultMap().containsKey(RepayChannelEnum.PAYMENT.toString())) {
                    updatePlan.setHbPreStatus("PAYMENT");
                }
                updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updatePlan.setFundRepayRequestId(repayTransBo.getBizSerial());
                updatePlan.setFundRepaidTime(new Date());
                Integer realInterest = totalInterest > stagePlan.getInterest() ? stagePlan.getInterest() : totalInterest > 0 ? totalInterest : 0;
                Integer actualAmouunt = stagePlan.getStageNo() == beginStage ? (stagePlan.getPrincipal() + realInterest + fee) : stagePlan.getPrincipal() + realInterest;
                updatePlan.setActualAmount(actualAmouunt);
                stagePlanMapper.updateByPrimaryKeySelective(updatePlan);
                totalInterest = totalInterest - stagePlan.getInterest();
            }
        }
    }

    /**
     * 更新还款计划中的资方还款状态
     *
     * @param stageOrderNo
     * @param stagePlanNo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateFundStatusToPayOff(String stageOrderNo, int stagePlanNo, Date payoffDt) {
        StagePlanExample stagePlanEx = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanEx).andStageOrderNoEqualTo(stageOrderNo)
                .andStageNoEqualTo(stagePlanNo);
        List<StagePlan> plans = stagePlanMapper.selectByExample(stagePlanEx);
        if (plans.stream().count() != 1) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "还款计划数据异常");
        }

        // 更新对应期号的还款计划的资方还款状态
        updateStagePlanFundStatusPayOff(stageOrderNo, stagePlanNo, payoffDt, true);

        // 判断是否更新订单的资方还款计划
        stageOrderService.updateFundStatusToPayOff(stageOrderNo, stagePlanNo, payoffDt);
    }

    public StagePlan getStagePlan(String orderNo, Date repayDate) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andRepayDateEqualTo(repayDate).andStageOrderNoEqualTo(orderNo);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return null;
        } else {
            return stagePlans.get(0);
        }
    }

    // 得到上一期的还款分期计划
    public StagePlan getLastStagePlan(StagePlan stagePlan) {
        if (stagePlan.getStageNo() == 1) {
            return null;
        }
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andStageNoEqualTo(stagePlan.getStageNo() - 1);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        return org.apache.commons.collections.CollectionUtils.isNotEmpty(stagePlans) ? stagePlans.get(0) : null;
    }

    public List<StagePlan> selectPlansGreaterThanOrEqualsToStageNo(String stageOrderNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo).andStageNoGreaterThanOrEqualTo(stageNo);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public List<StagePlan> getStagePlansBetween(String orderNo, int begin, int end) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo).andStageNoBetween(begin, end);
        stagePlanExample.setOrderByClause("stage_no");
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    // 统计线下提前还款，到期同步给资方的分期
    public Integer countSyncFundPlan(Date date) {
        StagePlanExample stagePlanExample = createExampleBySyncFundPlan(date);
        return stagePlanMapper.countByExample(stagePlanExample);
    }

    public List<StagePlan> getSyncFundPlanByLimit(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = setLimitQuery(createExampleBySyncFundPlan(date), begin, limit);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public StagePlanExample createExampleBySyncFundPlan(Date date) {
        Date realDate = new DateTime(date).plusDays(1).toDate();
        Integer graceDay = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal())).orElse(3);
        Date graceDate = new DateTime(date).plusDays(graceDay + 1).toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andRepayDateBetween(realDate, graceDate).andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString());
        return stagePlanExample;
    }

    public StagePlanExample setLimitQuery(StagePlanExample stagePlanExample, Integer begin, Integer limit) {
        initStagePlanExampleCriteria().apply(stagePlanExample);
        stagePlanExample.setOrderByClause("id asc limit " + begin + "," + limit);
        return stagePlanExample;
    }

    // 统计前一天资方还款成功的订单分期
    public Integer countFundRepaySuccessPlanByDate(Date date) {
        StagePlanExample stagePlanExample = createFundRepaySuccessPlanByDate(date);
        return stagePlanMapper.countByExample(stagePlanExample);
    }

    public StagePlanExample createFundRepaySuccessPlanByDate(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andFundRepaidTimeEqualTo(date).andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString()).andIsMarginIsNull();
        return stagePlanExample;
    }

    public List<StagePlan> getFundRepaySuccessPlanByLimit(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = setLimitQuery(createFundRepaySuccessPlanByDate(date), begin, limit);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    // 统计截止到今天已逾期的订单分期
    public Integer countAlreadyOverduePlanByDate(Date date) {
        StagePlanExample stagePlanExample = createAlreadyOverduePlanByDate(date);
        return stagePlanMapper.countByExample(stagePlanExample);
    }

    public StagePlanExample createAlreadyOverduePlanByDate(Date date) {
        Date beforeDate = new DateTime(date).plusDays(-119).toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andRepayDateBetween(beforeDate, date).andHbStatusEqualTo(StagePlanStatusEnum.LENDING.toString());
        return stagePlanExample;
    }

    public List<StagePlan> getAlreadyOverduePlanByLimit(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = setLimitQuery(createAlreadyOverduePlanByDate(date), begin, limit);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    // 统计代偿后订单昨天还款的总数
    public Integer countOverdueRepayPlanByDate(Date date) {
        StagePlanExample stagePlanExample = createdOverdueRepayPlanByDate(date);
        return stagePlanMapper.countByExample(stagePlanExample);
    }

    public StagePlanExample createdOverdueRepayPlanByDate(Date date) {
        Date afterDate = new DateTime(date).plusDays(1).toDate();
        Date beforeDate = new DateTime(date).plusDays(-119).toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andRepayDateBetween(beforeDate, date).andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andHbRepaidTimeBetween(date, afterDate).andIsMarginEqualTo(true);
        return stagePlanExample;
    }

    public List<StagePlan> getOverdueRepayPlanByLimit(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = setLimitQuery(createdOverdueRepayPlanByDate(date), begin, limit);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    /**
     * 获取date日期内还款计划发生变化的订单
     *
     * @param date
     * @return
     */
    public List<StagePlan> getRepayStageOrder(Date date) {

        StagePlanExample example = new StagePlanExample();
        initStagePlanExampleCriteria().apply(example).andHbRepaidTimeBetween(new DateTime(date).withTimeAtStartOfDay().toDate(), new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name());
        return stagePlanMapper.selectByExampleWithBLOBs(example);
    }

    // 根据资方的还款计划更新到本地
    public List<StagePlan> updateLocalPlanByBankPlan(RepayPlanStoreResult repayPlanStoreResult, StageOrder stageOrder) {
        List<StagePlan> affectPlans = Lists.newArrayList();
        Date date = new Date();
        List<StagePlan> stagePlans = queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        if (CollectionUtils.isEmpty(stagePlans)) {
            return affectPlans;
        }
        List<RepayPlanStoreResult.RepayPlan> plans = repayPlanStoreResult.getPlans();
        //结清的情况下，资方返回的totalAmount可能为0
        long count = plans.stream().filter(fundPlan -> fundPlan.getTotalAmount() == 0).count();
        //找出结清的那个分期
        long stageNo = stageOrder.getTotalStage() - count;
        //stageplan是本地的分期，plans是资方的分期
        plans.stream().forEach(plan -> stagePlans.stream()
                .filter(stagePlan -> stagePlan.getStageNo().intValue() == plan.getStageNo()).findFirst().ifPresent(stagePlan -> {
                    StagePlan updatePlan = new StagePlan();
                    updatePlan.setId(stagePlan.getId());
                    // 比较还款日期有没有变更
                    try {
                        if (DateTimeComparator.getInstance().compare(plan.getRepayDate(), stagePlan.getRepayDate()) != 0) {
                            String repayDate = DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYY_MM_DD);
                            String originalRepayDate = DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD);
                            String originParam;
                            String extraParam = stagePlan.getExtraParam();
                            BankStagePlanBo planBo = new BankStagePlanBo();
                            // 兼容之前已经存在的还款日变更
                            if (StringUtils.isNotBlank(extraParam) && extraParam.startsWith("20")) {
                                originParam = extraParam + "变更为：" + repayDate;
                            } else {
                                if (StringUtils.isNotBlank(extraParam)) {
                                    planBo = JSONObject.parseObject(extraParam, BankStagePlanBo.class);
                                }
                                originParam = originalRepayDate + "变更为：" + repayDate;
                            }
                            planBo.setRepayDateChangeLog(originParam);
                            updatePlan.setExtraParam(JSONObject.toJSONString(planBo));
                        }
                    } catch (Exception e) {
                        log.warn("还款日变更异常,本地还款计划:{}, 资方还款计划:{}", JSONObject.toJSONString(stagePlan), JSONObject.toJSONString(plan));
                    }
                    // 比较订单状态是否更新
                    if (BankPlanStatusEnum.PAY_OFF == plan.getCurrentStatus()) { // 如果资方的状态是结清
                        if (!StagePlanStatus.PAY_OFF.toString().equals(stagePlan.getFundStatus())) { // 本地的fundStatus不是结清，就更改状态
                            updatePlan.setFundStatus(StagePlanStatus.PAY_OFF.toString());
                            int actualAmount = plan.getPaidAmount() > 0 ? plan.getPaidAmount() : stagePlan.getPrincipal();
                            // 找到结清的首期
                            if (count > 0 && stagePlan.getStageNo() == stageNo) {
                                int remainPricipal = stagePlans.stream().filter(planTmp -> planTmp.getStageNo() > stageNo).mapToInt(StagePlan::getPrincipal).sum();
                                actualAmount = plan.getPaidAmount() > remainPricipal ? plan.getPaidAmount() - remainPricipal : plan.getPaidAmount();
                            }
                            if (actualAmount > stagePlan.getPrincipal() + stagePlan.getInterest()) {
                                updatePlan.setFee(actualAmount - stagePlan.getPrincipal() - stagePlan.getInterest());
                            }
                        }
                        updatePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                        // 资方的还款时间从返回中获取
                        if (plan.getRepaySuccessDate() != null) {
                            updatePlan.setFundRepaidTime(plan.getRepaySuccessDate());
                            updatePlan.setHbRepaidTime(plan.getRepaySuccessDate());
                        }
                        affectPlans.add(stagePlan);
                    }
                    //直接同步资方实还金额
                    if (plan.getPaidAmount() != null) {
                        updatePlan.setActualAmount(plan.getPaidAmount());
                    }
                    updatePlan.setUpdatedAt(date);

                    //更新总金额
                    updatePlan.setTotalAmount(plan.getTotalAmount());
                    //更新罚息
                    updatePlan.setDamageFee(plan.getDamageFee());
                    //更新手续费
                    updatePlan.setFee(plan.getFee());

                    stagePlanMapper.updateByPrimaryKeySelective(updatePlan);
                }));
        if (repayPlanStoreResult.getSettleUp() != null && repayPlanStoreResult.getSettleUp()) {
            if (StageOrderStatus.LENDING.toString().equals(stageOrder.getHbStatus())) {
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(stageOrder.getId());
                updateOrder.setHbStatus(StageOrderStatus.PAY_OFF.toString());
                updateOrder.setFundRepayTime(date);
                updateOrder.setSettleUpAt(date);
                updateOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        }
        return affectPlans;
    }

    protected boolean ifLightAsset(String bank, String assetId) {
        FundsPartner fundsPartner = configurationService.getFundsPartner(bank, assetId);
        if (fundsPartner == null) {
            return false;
        }
        AssetAttributeEnum code = AssetAttributeEnum.getAssetAttributeEnumByCode(fundsPartner.getAssetsAttribute());
        if (AssetAttributeEnum.LIGNT_ASSET.equals(code)) {
            return true;
        }
        return false;

    }

    public StagePlan firstUnRepayPlan(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo).andFundStatusEqualTo(StagePlanStatus.LENDING.toString());
        stagePlanExample.setOrderByClause("stage_no ASC limit 1");
        List<StagePlan> stagePlanList = stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return null;
        } else {
            return stagePlanList.get(0);
        }
    }

    public Boolean inLimitTime(String stageOrderNo) {
        StagePlan stagePlan = firstUnRepayPlan(stageOrderNo);
        if (stagePlan == null) {
            return false;
        }
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Map<String, Integer> repayCompensateDays = configs.getFundcoreRepayGracePeriod();
        Integer compensateDays = repayCompensateDays.get(bank);
        if (compensateDays == null) {
            compensateDays = 0;
        }
        return (new DateTime(stagePlan.getRepayDate()).plusDays(compensateDays)
                .isBefore(new DateTime().withTimeAtStartOfDay()))
                // 华夏不判断-核心要求
                && (BankEnum.FUQIHXB.name().equalsIgnoreCase(bank) || StringUtils.isBlank(stagePlan.getExtraParam()));
    }

    /**
     * 统计当日剩余还款总本金
     *
     * @return
     */
    public Long sumPrincipalByExample(Date execDate) {
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal()).andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andCreatedAtLessThanOrEqualTo(execDate);
        // 截止到昨天所有未还本金
        Long sumPrincipal = stagePlanMapper.sumPrincipalByExample(example);
        StagePlanExample example1 = new StagePlanExample();
        example1.createCriteria().andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal()).andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andHbRepaidTimeEqualTo(execDate);
        Long paidPrincipalDay = stagePlanMapper.sumPrincipalByExample(example1);
        if (sumPrincipal == null) {
            sumPrincipal = new Long("0");
        }
        if (paidPrincipalDay == null) {
            paidPrincipalDay = new Long("0");
        }

        return sumPrincipal.longValue() - paidPrincipalDay.longValue();
    }

    public StagePlan getCurrentPlan(String stageOrderNo) {
        return getPlanByDate(stageOrderNo, new Date());
    }

    ;

    public StagePlan getPlanByDate(String stageOrderNo, Date date) {
        List<StagePlan> stagePlans = getStagePlanByStageOrderNo(stageOrderNo);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return null;
        }
        DateTime reqDate = new DateTime(date);
        for (int i = 0; i < stagePlans.size() - 1; i++) {
            StagePlan stagePlan = stagePlans.get(i + 1);
            if (reqDate.isAfter(new DateTime(stagePlans.get(i).getRepayDate())) && !reqDate.isAfter(new DateTime(stagePlan.getRepayDate()))) {
                return stagePlans.get(i + 1);
            }
        }
        if (!reqDate.isAfter(new DateTime(stagePlans.get(0).getRepayDate()))) {
            return stagePlans.get(0);
        }
        return null;
    }

    /**
     * 替换还款计划中的订单号
     *
     * @param newStageOrderNo
     * @param stageOrderNo
     */
    public void replaceStagePlanNo(String newStageOrderNo, String stageOrderNo) {
        stagePlanMapper.replaceStageOrderNo(newStageOrderNo, stageOrderNo, getBank());
    }

    public List<StagePlan> selectPlansLessThanStageNo(String orderNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo).andStageNoLessThan(stageNo);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public List<StagePlan> listByLessStageNoAndFundStatus(String orderNo, Integer stageNo, String fundStatus) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo).andStageNoLessThan(stageNo).andFundStatusEqualTo(fundStatus);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    /**
     * 查询约定还款日是指定日期的分期计划的总数
     */
    public Integer countRepayDetailByRepayDate(Date date) {
        return stagePlanMapper.countByExample(createRepayDetailByRepayDate(date));
    }

    /**
     * 查询约定还款日是指定日期的分期计划明细
     */
    public List<StagePlan> listRepayDetailByRepayDateAndLimit(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = setLimitQuery(createRepayDetailByRepayDate(date), begin, limit);
        initStagePlanExampleCriteria().apply(stagePlanExample);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public StagePlanExample createRepayDetailByRepayDate(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andRepayDateEqualTo(date);
        return stagePlanExample;
    }

    public void updatePlanGtStageNo(String orderNo, Integer stageNo, StagePlan newPlan) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo).andStageNoGreaterThan(stageNo);
        stagePlanMapper.updateByExampleSelective(newPlan, stagePlanExample);
    }

    public List<StagePlan> queryStagePlanByOrderWithBLOBs(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo);
        return stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
    }

    public List<BankStagePlanBo.BalanceItem> calcPlanOweComponents(List<BankStagePlanBo.BalanceItem> components, List<BankStagePlanBo.BalanceItem> realComponents) {
        if (CollectionUtils.isEmpty(components)) {
            return null;
        }

        List<BankStagePlanBo.BalanceItem> oweComponents = JSON.parseArray(JSON.toJSONString(components), BankStagePlanBo.BalanceItem.class);
        if (CollectionUtils.isNotEmpty(realComponents)) {
            oweComponents.forEach(oweComponent -> {
                realComponents.stream().filter(realComponent -> realComponent.getType().equals(oweComponent.getType())).findFirst().ifPresent(realComponent -> {
                    if (realComponent.getAmount() != null && oweComponent.getAmount() != null) {
                        int amount = oweComponent.getAmount() - realComponent.getAmount();
                        oweComponent.setAmount(amount < 0 ? 0 : amount);
                    }
                });
            });
        }

        return oweComponents;
    }

    /**
     * 更新还款计划
     *
     * @param repayResult
     * @param stageNos
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanStatus(RepayResult repayResult, Integer splitAmount, List<Integer> stageNos) {
        String orderNo = repayResult.getOrderNo();
        OptionalInt minStage = stageNos.stream().mapToInt(stageNo -> stageNo).min();
        OptionalInt maxStage = stageNos.stream().mapToInt(stageNo -> stageNo).max();
        Long repayAmount = repayResult.getRepayAmount();
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andStageOrderNoEqualTo(orderNo)
                .andStageNoEqualTo(minStage.getAsInt());
        StagePlan stagePlan = new StagePlan();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bankAmount", String.valueOf(new BigDecimal(splitAmount).setScale(0, BigDecimal.ROUND_DOWN)));
        jsonObject.put("shuheAmount", String.valueOf(new BigDecimal(repayAmount).subtract(new BigDecimal(splitAmount)).setScale(0, BigDecimal.ROUND_DOWN)));
        stagePlan.setExtraParam(jsonObject.toJSONString());
        stagePlanMapper.updateByExampleSelective(stagePlan, stagePlanExample);

        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        if (BankEnum.XISHBANK.name().equals(bank) || BankEnum.XIANBANK.name().equals(bank) || BankEnum.QINNOBANK.name().equals(bank) || BankEnum.DYCCB.name().equals(bank)) {
            //锡商还款通过消费消息
            return;
        }

        // 更新还呗状态为PAY_OFF
        StagePlanExample stagePlanExampleToHbStatus = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExampleToHbStatus)
                .andStageOrderNoEqualTo(orderNo)
                // 更新多条或一条
                .andStageNoIn(stageNos)
                // 如果消息已驱动修改为PAY_OFF则不再改动
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.toString());
        StagePlan stagePlanToHbStatus = new StagePlan();
        stagePlanToHbStatus.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
        stagePlanToHbStatus.setHbRepaidTime(Optional.ofNullable(repayResult.getRepayTime()).orElse(new Date()));
        stagePlanMapper.updateByExampleSelective(stagePlanToHbStatus, stagePlanExampleToHbStatus);
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (order.getTotalStage() == maxStage.getAsInt()) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setHbStatus(StageOrderStatus.PAY_OFF.toString());
            updateOrder.setSettleUpAt(Optional.ofNullable(repayResult.getRepayTime()).orElse(new Date()));
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

    }

    /**
     * 获取资方分账金额
     *
     * @param stagePlans
     * @param isOffline  是否线下还款
     * @return
     */
    public Integer getAmount(List<StagePlan> stagePlans, boolean isOffline, boolean isAdvSettle) {
        if (isAdvSettle) {
            int minStage = stagePlans.stream().mapToInt(StagePlan::getStageNo).min().getAsInt();
            int maxStage = stagePlans.stream().mapToInt(StagePlan::getStageNo).max().getAsInt();
            // 获取扣款金额
            Integer repaidAmount = stagePlans.stream()
                    .filter(stagePlan -> stagePlan.getStageNo() == (isOffline ? maxStage : minStage))
                    .map(stagePlan -> {
                        String extraParam = stagePlan.getExtraParam();
                        return Strings.isNullOrEmpty(extraParam) ? null : JSONObject.parseObject(extraParam);
                    })
                    .filter(extraParam -> extraParam != null)
                    .map(json -> {
                        Integer bankAmount = json.getInteger(SplitAmountConstant.BANK_AMOUNT);
//                    Integer shuheAmount = json.getInteger(SplitAmountConstant.SHUHE_AMOUNT);
                        Integer bankDueAmount = json.getInteger(SplitAmountConstant.BANK_DUE_AMOUNT);
                        return convert(bankAmount) + convert(bankDueAmount);
                    })
                    .reduce(Math::addExact)
                    .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "分账金额不存在"));
            return repaidAmount;
        } else {
            return stagePlans.stream()
                    .map(stagePlan -> {
                        int damageFee = stagePlan.getDamageFee() == null ? 0 : stagePlan.getDamageFee();
                        return stagePlan.getPrincipal() + stagePlan.getInterest() + damageFee;
                    })
                    .reduce(Math::addExact)
                    .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "分账金额不存在"));
        }
    }

    private int convert(Integer amount) {
        return amount == null ? 0 : amount;
    }

    public Integer getAmount(List<StagePlan> stagePlans, boolean isOffline) {
        return getAmount(stagePlans, isOffline, false);
    }

    public StagePlan getStagePlanByStage(String orderNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo)
                .andStageNoEqualTo(stageNo);
        List<StagePlan> stagePlanList = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return null;
        }
        return stagePlanList.get(0);
    }


    /**
     * 查询还款结果
     *
     * @param orderNo
     * @param stageNos
     * @return
     */
    public List<StagePlan> getStagePlansWithBlobs(String orderNo, List<Integer> stageNos) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo)
                .andStageNoIn(stageNos);
        return stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
    }

    public StagePlan getStagePlansWithBlobs(String orderNo, Integer stageNo) {
        List<StagePlan> stagePlansWithBlobs = getStagePlansWithBlobs(orderNo, Arrays.asList(stageNo));
        return CollectionUtils.isNotEmpty(stagePlansWithBlobs) ? stagePlansWithBlobs.get(0) : null;
    }

    public StagePlan getStagePlanWithBlobsByLoanNo(String loanNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andLoanReceiptNoEqualTo(loanNo)
                .andStageNoEqualTo(stageNo);
        List<StagePlan> stagePlanList = stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
        return CollectionUtils.isNotEmpty(stagePlanList) ? stagePlanList.get(0) : null;
    }

    public List<Integer> getStageNoList(Integer stageNo, StageOrder stageOrder) {
        List<Integer> integerList = null;
        if (stageNo.equals(stageOrder.getTotalStage()) && stageOrder.getSettleUpAt() != null) {
            List<StagePlan> stagePlanList = getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            integerList = stagePlanList.stream().filter(stagePlan ->
                    stagePlan.getHbRepaidTime() != null
                            && DateUtils.compareDateByMonth(stagePlan.getHbRepaidTime(), stageOrder.getSettleUpAt())
                            && StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus())
                            && StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())
                            && stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime())) >= 0).map(StagePlan::getStageNo).sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        }
        return integerList;
    }

    public int updateByPrimaryKeySelective(StagePlan updateStagePlan) {
        return stagePlanMapper.updateByPrimaryKeySelective(updateStagePlan);
    }

    public void updateByPrimaryKey(StagePlan updateStagePlan) {
        stagePlanMapper.updateByPrimaryKey(updateStagePlan);
    }

    public void deletePlansByOrderNo(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo);
        stagePlanMapper.deleteByExample(stagePlanExample);
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.SUPPORTS)
    public void updatePlanByOrderNoAndStageNoList(StagePlan updateStagePlan, String orderNo, List<Integer> stageList) {
        StagePlanExample example = new StagePlanExample();
        initStagePlanExampleCriteria().apply(example).andStageOrderNoEqualTo(orderNo).andStageNoIn(stageList);
        stagePlanMapper.updateByExampleSelective(updateStagePlan, example);
    }

    public void updatePlanByOrderNoAndStageNo(StagePlan updatePlan, String stageOrderNo, Integer minStageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo).andStageNoEqualTo(minStageNo);
        stagePlanMapper.updateByExampleSelective(updatePlan, stagePlanExample);
    }

    public List<StagePlan> getPlanByHbRepaidTimeBetween(Date beginDate, Date endDate) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andHbRepaidTimeBetween(beginDate,
                        endDate);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public List<StagePlan> listStagePlanByOrderNo(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andStageOrderNoEqualTo(stageOrderNo);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public StagePlan selectByPrimaryKey(int id) {
        return stagePlanMapper.selectByPrimaryKey(id);
    }

    public Integer countByCondition(StagePlanCondition condition) {
        return stagePlanMapper.countByExample(createStagePlanExample(condition));
    }

    public List<StagePlan> listByCondition(StagePlanCondition condition) {
        StagePlanExample stagePlanExample = createStagePlanExample(condition);
        if (condition.getBegin() != null && condition.getLimit() != null) {
            stagePlanExample.setOrderByClause("id asc limit " + condition.getBegin() + "," + condition.getLimit());
        } else if (!StringUtils.isEmpty(condition.getOrderBy())) {
            stagePlanExample.setOrderByClause(condition.getOrderBy());
        }
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    private StagePlanExample createStagePlanExample(StagePlanCondition condition) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        StagePlanExample.Criteria criteria = initStagePlanExampleCriteria().apply(stagePlanExample);
        if (condition.getIdGreater() != null) {
            criteria.andIdGreaterThan(condition.getIdGreater());
        }
        if (condition.getRepayDate() != null) {
            criteria.andRepayDateEqualTo(condition.getRepayDate());
        }
        if (condition.getHbRepaidTimeLessThan() != null) {
            criteria.andHbRepaidTimeLessThan(condition.getHbRepaidTimeLessThan());
        }

        if (condition.getHbRepaidTimeGreaterOrEqual() != null) {
            criteria.andHbRepaidTimeGreaterThanOrEqualTo(condition.getHbRepaidTimeGreaterOrEqual());
        }
        if (condition.getRepayDateLessOrEqual() != null) {
            criteria.andRepayDateLessThanOrEqualTo(condition.getRepayDateLessOrEqual());
        }

        if (condition.getRepayDateGreaterOrEqual() != null) {
            criteria.andRepayDateGreaterThanOrEqualTo(condition.getRepayDateGreaterOrEqual());
        }

        if (condition.getRepayDateGreater() != null) {
            criteria.andRepayDateGreaterThan(condition.getRepayDateGreater());
        }
        if (condition.getRepayDateLess() != null) {
            criteria.andRepayDateLessThan(condition.getRepayDateLess());
        }
        if (condition.getHbStatus() != null) {
            criteria.andHbStatusEqualTo(condition.getHbStatus());
        }

        if (condition.getHbPreStatus() != null) {
            criteria.andHbPreStatusEqualTo(condition.getHbPreStatus());
        }

        if (condition.getFundPreStatus() != null) {
            criteria.andFundPreStatusEqualTo(condition.getFundPreStatus());
        }
        if (condition.getFundStatus() != null) {
            criteria.andFundStatusEqualTo(condition.getFundStatus());
        }
        if (condition.getReconState() != null) {
            criteria.andReconStateEqualTo(condition.getReconState());
        }
        if (condition.getStageOrderNo() != null) {
            criteria.andStageOrderNoEqualTo(condition.getStageOrderNo());
        }

        if (condition.getAssetId() != null) {
            criteria.andAssetIdEqualTo(condition.getAssetId());
        }

        if (CollectionUtils.isNotEmpty(condition.getStageNoList())) {
            criteria.andStageNoIn(condition.getStageNoList());
        }
        if (CollectionUtils.isNotEmpty(condition.getHbRepaidTimeBetween()) && condition.getHbRepaidTimeBetween().size() == 2) {

            criteria.andHbRepaidTimeBetween(condition.getHbRepaidTimeBetween().get(0), condition.getHbRepaidTimeBetween().get(1));
        }
        if (condition.getIsMargin() != null) {
            criteria.andIsMarginEqualTo(condition.getIsMargin());
        }
        if (StringUtils.isNotBlank(condition.getDebtTransferLabel())) {
            criteria.andDebtTransferLabelEqualTo(condition.getDebtTransferLabel());
        }
        return stagePlanExample;
    }

    public List<StagePlan> listByHbRepaidTimeBetweenAndFundStatus(String fundStatus, Date beginDate, Date endDate) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andFundStatusEqualTo(fundStatus)
                .andHbRepaidTimeBetween(beginDate, endDate);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public List<StagePlan> listByBetweenRepayDateAndLessHbRepaidTime(String fundStatus, String hbStatus, Date lessHbRepaidTime, Date beginRepayDate, Date endRepayDate) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andFundStatusEqualTo(fundStatus)
                .andHbStatusEqualTo(hbStatus)
                .andHbRepaidTimeLessThan(lessHbRepaidTime)
                .andRepayDateBetween(beginRepayDate, endRepayDate);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    /**
     * TODO  start == sql 待优化
     */

    public List<StagePlan> select4Rec(Map<String, Object> map, int freeday, String reconState) {
        return stagePlanMapper.select4Rec(map, freeday, reconState, getBank());
    }

    public List<StagePlan> selectOverdueList(Date date, int freeday, String reconState) {
        return stagePlanMapper.selectOverdueList(date, freeday, getBank(), reconState);
    }

    public List<StagePlan> getOverDueStagePlans() {
        StagePlanExample stagePlanExample = new StagePlanExample();
        Date currentDate = DateUtils.getStartTimeOfDay(new Date());
        stagePlanExample.createCriteria().andFundEqualTo(getBank())
                .andRepayDateLessThan(currentDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.toString());
        return stagePlanMapper.selectByExample(stagePlanExample);
    }


    public List<StagePlan> getPlansByOrderNoAndFundStatus(String orderNo, String fundStatus) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andStageOrderNoEqualTo(orderNo)
                .andFundStatusEqualTo(fundStatus);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public List<StagePlan> getPlansByHbStatusAndHbRepaidTimeBetween(String hbStatus, Date begin, Date end) {
        StagePlanExample example = new StagePlanExample();
        initStagePlanExampleCriteria().apply(example).andHbRepaidTimeBetween(begin, end)
                .andHbStatusEqualTo(hbStatus);
        return stagePlanMapper.selectByExample(example);
    }

    public List<StagePlan> getPlansByOrderNoAndHbRepaidTimeBetween(String stageOrderNo, Date begin, Date end) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(stageOrderNo)
                .andHbRepaidTimeBetween(begin, end);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    /** TODO  end == sql 待优化 */

    /**
     * 保存还款计划
     * 记录对账还款计划
     *
     * @param plans
     * @param lendForm
     */
    public void batchInsertPlan(List<RepayPlanStoreResult.RepayPlan> plans, LendForm lendForm) {
        List<StagePlan> stagePlans = buildStagePlans(plans, lendForm.getStageOrderNo());
        stageService.batchInsertStagePlan(stagePlans);

        ClearingLendTransContext lendTransContext = ClearingLendTransContext.builder()
                .assetPlans(plans)
                .stagePlans(stagePlans)
                .bank(lendForm.getBank())
                .stageOrderNo(lendForm.getStageOrderNo())
                .loanLifeToken(lendForm.getLoanLifeToken())
                .build();

        clearingRepayHandlerFactory.findHandler(ClearingBizType.LEND_SUCCESS).handle(lendTransContext);
    }


    /**
     * 根据数据库表拼装还款计划列表
     *
     * @param repayPlanList
     * @param stageOrderNo
     * @return
     */
    public List<StagePlan> buildStagePlans(List<RepayPlanStoreResult.RepayPlan> repayPlanList,
                                           String stageOrderNo) {
        StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(stageOrderNo);
        List<StagePlan> stagePlanList = Lists.newArrayList();
        for (RepayPlanStoreResult.RepayPlan repayPlan : repayPlanList) {
            if (repayPlan.getStageNo() == 0) {
                continue;
            }
            StagePlan stagePlan = new StagePlan();
            // 订单编号
            stagePlan.setStageOrderNo(stageOrderNo);
            // 还款计划编号
            stagePlan.setStagePlanNo(genStagePlanNo(stageOrder, repayPlan));
            // 订单ID
            stagePlan.setOrderId(stageOrder.getId());
            // 本期
            stagePlan.setStageNo(repayPlan.getStageNo());
            //总期数
            stagePlan.setTotalStage(stageOrder.getTotalStage());
            //还款日期
            stagePlan.setRepayDate(repayPlan.getRepayDate());
            // 本金
            stagePlan.setPrincipal(repayPlan.getPrincipal());
            // 利息
            stagePlan.setInterest(repayPlan.getInterest());
            // 还款总金额
            stagePlan.setTotalAmount(repayPlan.getTotalAmount());
            //手续费
            stagePlan.setFee(repayPlan.getFee());
            // 罚息
            stagePlan.setDamageFee(repayPlan.getDamageFee());
            //资金方
            stagePlan.setFund(stageOrder.getFund());

            // 还呗还款状态
            stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.toString());
            // 资方还款状态
            stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.toString());
            // 资方借据号
            stagePlan.setLoanReceiptNo(stageOrder.getLoanReceiptNo());
            stagePlan.setBizSerial(stageOrder.getBizSerial());
            stagePlan.setTransSerial(stageOrder.getTransSerial());
            stagePlan.setReconState(ReconResultStatus.UNRECON.toString());
            stagePlan.setFundRepayRequestId(repayPlan.getRepayId());
            //资产编号
            stagePlan.setAssetId(stageOrder.getAssetId());

            String repaySyncConfig = configsService.getRepayPlanSource(stageOrder.getFund(), stageOrder.getAssetId());
            boolean useLoanCorePlan = configsService.useLoanCorePlan(stageOrder.getFund(), stageOrder.getAssetId());
            // 针对信托类用核心还款计划的，扩展字段落核心传过来的数据
            if (!Strings.isNullOrEmpty(repaySyncConfig)
                    && CommonConstant.REPAY_SYNC_LOANCORE.equals(repaySyncConfig)
                    && useLoanCorePlan) {
                stagePlan.setExtraParam(JSONObject.toJSONString(repayPlan.getExtParam()));
            } else if (CollectionUtils.isNotEmpty(repayPlan.getComponents()) || CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
                //对于金额组成成分多的全都放这个字段里
                stagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                        .components(repayPlan.getComponents())
                        .realComponents(repayPlan.getRealComponents())
                        .build()));
            }

            //分期计划表要不要加一个申请号字段，用于对账
            stagePlanList.add(stagePlan);
        }
        return stagePlanList;
    }

    /**
     * 获取订单编号
     *
     * @param stageOrder
     * @param repayPlan
     * @return
     */
    private String genStagePlanNo(StageOrder stageOrder, RepayPlanStoreResult.RepayPlan repayPlan) {
        return new StringBuilder(stageOrder.getStageOrderNo())
                .append(String.format("%02d", stageOrder.getTotalStage()))
                .append(String.format("%02d", repayPlan.getStageNo() - 1))
                .toString();
    }

    public List<StagePlan> selectByExample(StagePlanExample stagePlanExample) {
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public int countByExample(StagePlanExample stagePlanExample) {
        return stagePlanMapper.countByExample(stagePlanExample);
    }

    public int updatePayOff(RepayPlanItemBo repayPlanItemBo, FundCoreRepayReconContext context) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andStageOrderNoEqualTo(repayPlanItemBo.getStageOrderNo())
                .andStageNoEqualTo(repayPlanItemBo.getStageNo());
        StagePlan stagePlan = new StagePlan();
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlanItemBo.getFundStatus()) {
            stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        }
        stagePlan.setReconState(repayPlanItemBo.getReconState());
        stagePlan.setFundRepaidTime(repayPlanItemBo.getFundRepaidTime());
        stagePlan.setActualAmount(repayPlanItemBo.getActualRepaidTotalAmount());
        if (ClearingRepayLabelEnum.BUYBACK.getCode().equals(repayPlanItemBo.getActualLabel())) {
            stagePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
            stagePlan.setIsMargin(true);
        }
        if (ClearingRepayLabelEnum.COMPENSATORY.getCode().equals(repayPlanItemBo.getActualLabel())) {
            stagePlan.setIsMargin(true);
        }
        stagePlan.setExtraParam(buildExtraParam(repayPlanItemBo, context));

        return stagePlanMapper.updateByExampleSelective(stagePlan, stagePlanExample);
    }

    private String buildExtraParam(RepayPlanItemBo repayPlanItemBo, FundCoreRepayReconContext context) {
        try {
            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanItemBo.getExtraComponent());
            if (clearingExtraComponentBo.getBankAmount() != null && context.getExtraObj() != null) {
                StagePlan stagePlansWithBlobs = getStagePlansWithBlobs(repayPlanItemBo.getStageOrderNo(), repayPlanItemBo.getStageNo());
                String extraParam = stagePlansWithBlobs.getExtraParam();
                JSONObject jsonObject = StringUtils.isBlank(extraParam) ? new JSONObject() : JSONObject.parseObject(extraParam);
                if (!jsonObject.containsKey(SplitAmountConstant.BANK_AMOUNT)) {
                    jsonObject.putAll(JSONObject.parseObject(repayPlanItemBo.getExtraComponent()));
                    return jsonObject.toJSONString();
                }
            }
        } catch (Exception e) {
            log.warn("构建扩展参数异常,{}", JSONObject.toJSONString(repayPlanItemBo), e);
        }
        return null;
    }


    /**
     * 还款计划还呗状态是否已结清
     *
     * @param orderNo
     * @param stageNos
     * @return
     */
    public boolean isStagePlanHbPayOff(String orderNo, List<Integer> stageNos) {
        StagePlanExample example = new StagePlanExample();
        initStagePlanExampleCriteria().apply(example).andStageOrderNoEqualTo(orderNo)
                .andStageNoIn(stageNos)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString());
        int size = stagePlanMapper.countByExample(example);
        return size == stageNos.size();
    }

    public boolean isStagePlanHbPayOff(String orderNo) {
        StagePlanExample example = new StagePlanExample();
        initStagePlanExampleCriteria().apply(example).andStageOrderNoEqualTo(orderNo)
                .andHbStatusNotEqualTo(StagePlanStatusEnum.PAY_OFF.name());
        int size = stagePlanMapper.countByExample(example);
        return size == 0;
    }

    public List<StagePlan> listFundMarginPlan(String fundStatus, Date fundRepaidTime, Boolean isMargin) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andFundStatusEqualTo(fundStatus)
                .andFundRepaidTimeEqualTo(fundRepaidTime)
                .andIsMarginEqualTo(isMargin);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    public List<StagePlan> listFundMarginPlan(String fundStatus, Boolean isMargin, String orderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andFundStatusEqualTo(fundStatus)
                .andStageOrderNoEqualTo(orderNo)
                .andIsMarginEqualTo(isMargin);
        return stagePlanMapper.selectByExample(stagePlanExample);
    }


    public int updateBackRepayRecon(RepayPlanItemBo repayPlanItemBo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andStageOrderNoEqualTo(repayPlanItemBo.getStageOrderNo())
                .andStageNoEqualTo(repayPlanItemBo.getStageNo());
        StagePlan stagePlan = new StagePlan();
        if (ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == repayPlanItemBo.getFundStatus()) {
            stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        }
        stagePlan.setReconState(repayPlanItemBo.getReconState());
        stagePlan.setFundRepaidTime(repayPlanItemBo.getFundRepaidTime());
        stagePlan.setActualAmount(repayPlanItemBo.getActualRepaidTotalAmount());
        List<ClearingRepayLabelEnum> clearingRepayLabelEnums = Lists.newArrayList(ClearingRepayLabelEnum.BUYBACK, ClearingRepayLabelEnum.COMPENSATORY);
        if (!clearingRepayLabelEnums.contains(repayPlanItemBo.getActualLabel())) {
            stagePlan.setFundPreStatus("");
            stagePlan.setIsMargin(false);
        }
        return stagePlanMapper.updateByExampleSelective(stagePlan, stagePlanExample);
    }

    public List<StagePlan> getStagePlanByOrderNoAndStageNo(String orderNo, List<Integer> stageNos, String bank) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample).andStageOrderNoEqualTo(orderNo)
                .andStageNoIn(stageNos)
                .andFundEqualTo(bank);
        return stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
    }


    public boolean getStagePlansIsMarginBystageOrderNo(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andIsMarginEqualTo(true);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
        if (stagePlans.isEmpty()) {
            return false;
        }
        return true;
    }

    public boolean getLastStagePlansIsMarginBystageOrderNo(String stageOrderNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andStageNoEqualTo(stageNo)
                .andIsMarginEqualTo(true);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
        if (stagePlans.isEmpty()) {
            return false;
        }
        return true;
    }

    public List<StagePlan> getStagePlansIsMarginBystageOrderNos(List<String> ossOrderList) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andStageOrderNoIn(ossOrderList)
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andIsMarginEqualTo(true);
        return stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
    }

    public List<StagePlan> queryOrdersByStatusisAndMarginAndRepaidTimeBetween(Date strDate, Date endDate) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        initStagePlanExampleCriteria().apply(stagePlanExample)
                .andFundRepaidTimeBetween(strDate, endDate)
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andIsMarginEqualTo(true);
        return stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
    }

    /**
     * 检查还款日并记录错误
     * <p>
     * 该方法检查还款计划的第一期还款日是否符合预期的还款日规则，并记录任何不一致的情况。
     * </p>
     *
     * @param stageOrderNo 订单号
     * @param plans 还款计划列表
     */
    public void checkRepayDayAndRecordError(String stageOrderNo, List<RepayPlanStoreResult.RepayPlan> plans) {
        if (CollectionUtils.isEmpty(plans)) {
            return;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        // 青岛银行排除，由于青岛本身就会跨日
        List<String> excludeBankList = Arrays.asList(BankEnum.BQDBANK.name(), BankEnum.BQD.name(), BankEnum.SPDBANK.name());
        if (excludeBankList.contains(stageOrder.getFund())) {
            return;
        }

        // 获取资金配置中心还款日规则
        FundConfigLendConfig lendConfig = configurationService.getLendConfig(stageOrder.getFund(), stageOrder.getAssetId());
        RepayDaySetOfMonthEndConfig repayDaySetOfMonthEndConfig =
                Optional.ofNullable(lendConfig.getRepayPlanModule())
                        .map(RepayPlanModule::getRepayDaySetOfMonthEnd)
                        .orElse(null);
        if (repayDaySetOfMonthEndConfig == null) {
            return;
        }

        // 获取还款计划第一期应还款日
        Optional<RepayPlanStoreResult.RepayPlan> minPlan = plans.stream().min(Comparator.comparingInt(p -> p.getStageNo()));
        RepayPlanStoreResult.RepayPlan repayPlan = minPlan.orElse(null);

        // 实际还款日
        int actualRepayDay;

        try {
            // 如果是放款日对日
            if (RepayDayTypeEnum.DAY2DAY.name().equals(repayDaySetOfMonthEndConfig.getType())) {
                // 获取首期应还款日
                int expectRepayDay = DateUtils.getDay(DateUtils.addMonth(stageOrder.getBizDate(), 1));
                // 首期实际还款日
                actualRepayDay = DateUtils.getDay(repayPlan.getRepayDate());

                if (expectRepayDay != actualRepayDay) {
                    addLogMonitor(stageOrder);
                    log.error("还款计划写入表异常，还款计划应还款日与业务配置还款日不一致, stage_order_no:{} repay_plan:{}", stageOrderNo, JSON.toJSONString(repayPlan));
                }

            } else if (RepayDayTypeEnum.DAY2DAY_ME.name().equals(repayDaySetOfMonthEndConfig.getType())) {
                // 如果是放款日对日&月末固定日

                int lendDay = DateUtils.getDay(stageOrder.getBizDate());
                repayDaySetOfMonthEndConfig.getMonthEndDays()
                        .stream().filter(day -> day == lendDay)
                        .findFirst()
                        .ifPresent(day -> {
                            if (DateUtils.getDay(repayPlan.getRepayDate()) != repayDaySetOfMonthEndConfig.getFixedDay()) {
                                addLogMonitor(stageOrder);
                                log.error("还款计划写入表异常，还款计划应还款日与业务配置还款日不一致, stage_order_no:{} repay_plan:{}", stageOrderNo, JSON.toJSONString(repayPlan));
                            }
                        });
            }
        } catch (Exception e) {
            log.error("还款计划还款日规则校验失败, stage_order_no:{}", stageOrderNo, e);
        }
    }

    private void addLogMonitor(StageOrder stageOrder) {
        LogMonitorUtil.log(FUND_REPAY_PLAN_DAY_NOT_CONFIG_BIZ_KEY, () -> {
            Map<String, Object> jsonMap = new HashMap<>(8);
            jsonMap.put(LogMonitorUtil.MONITOR_KEY_BANK, stageOrder.getFund());
            jsonMap.put(LogMonitorUtil.MONITOR_KEY_TIMES, 1);
            return jsonMap;
        });
    }

    /**
     * 获取loancore 双保费原始担保费
     *
     * @return
     */
    public void dealWarrantyFee(String stageOrderNo, String fund, Boolean isSyncFund, List<StagePlan> stagePlans) {
        if (configs.getBankAssetidList().containsKey(CommonConstant.GUARANTEE_FEE_SAVE_STAGE_PlAN)
                && configs.getBankAssetidList().get(CommonConstant.GUARANTEE_FEE_SAVE_STAGE_PlAN).contains(fund)) {
            //如果配了只保存保费到还款计划，那么无需在放款协议生成时候同步还款计划给资方
            if (configs.getBankAssetidList().containsKey(CommonConstant.ONLY_GUARANTEE_FEE_SAVE_STAGE_PlAN)
                    && configs.getBankAssetidList().get(CommonConstant.ONLY_GUARANTEE_FEE_SAVE_STAGE_PlAN).contains(fund)) {
                isSyncFund = false;
            }
            StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(stageOrderNo);
            //排除不需要同步的资金包
            if (configs.getBankAssetidList().containsKey(CommonConstant.GUARANTEE_FEE_NO_SAVE_STAGE_PlAN_ASSET_ID)
                    && configs.getBankAssetidList().get(CommonConstant.GUARANTEE_FEE_NO_SAVE_STAGE_PlAN_ASSET_ID).contains(stageOrder.getAssetId()) && isSyncFund) {
                return;
            }
            if (stageOrder != null && Arrays.asList("PAY_OFF", "LENDING").contains(stageOrder.getFundStatus())) {
                if (stagePlans == null) {
                    stagePlans = queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
                }
                List<LoanTermNewItemFeignV2> termList = resourceMappingTool.getTermList(stageOrder.getUid(), stageOrder.getStageOrderNo());
                stagePlans.forEach(stagePlan -> {
                    String stage = String.valueOf(stagePlan.getStageNo());
                    Optional<LoanTermNewItemFeignV2> matchingTerm = termList.stream()
                            .filter(term -> term.getTermNo().equals(stage))
                            .findFirst();
                    if (matchingTerm.isPresent()) {
                        Integer orGurrantyFee1 = getBnpOriSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_IN, matchingTerm.get());  //保1
                        Integer orGurrantyFee2 = getBnpOriSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_OUT, matchingTerm.get()); //保2
                        Integer repaidGurrantyFee1 = getBnpRepaidSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_IN, matchingTerm.get());  //保1
                        Integer repaidGurrantyFee2 = getBnpRepaidSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_OUT, matchingTerm.get()); //保2
                        Integer orInterest = getBnpOriSchAmtByType("INTEREST", matchingTerm.get());  //原始分期利息
                        Integer repaidInterest = getBnpRepaidSchAmtByType("INTEREST", matchingTerm.get()); //已还分期利息
                        Integer oriGuaranteeFee = getBnpOriSchAmtByType("GUARANTEE_FEE", matchingTerm.get());  //原始担保费
                        Integer repaidGuaranteeFee = getBnpRepaidSchAmtByType("GUARANTEE_FEE", matchingTerm.get()); //已还担保费

                        JSONObject extraParam = JSONObject.parseObject(stagePlan.getExtraParam());
                        if (extraParam == null || extraParam.get("components") == null) {
                            extraParam = new JSONObject();
                            JSONArray components = new JSONArray();
                            extraParam.put("components", components);
                        }
                        JSONArray components = extraParam.getJSONArray("components");
                        if (components != null) {
                            components.add(BankStagePlanBo.BalanceItem.builder().type("GUARANTEE_FEE_1").amount(orGurrantyFee1).build());
                            components.add(BankStagePlanBo.BalanceItem.builder().type("GUARANTEE_FEE_2").amount(orGurrantyFee2).build());
                            components.add(BankStagePlanBo.BalanceItem.builder().type("REPAID_GUARANTEE_FEE_1").amount(repaidGurrantyFee1).build());
                            components.add(BankStagePlanBo.BalanceItem.builder().type("REPAID_GUARANTEE_FEE_2").amount(repaidGurrantyFee2).build());
                            //原始利息
                            components.add(BankStagePlanBo.BalanceItem.builder().type("ORINTEREST").amount(orInterest).build());
                            //已还利息
                            components.add(BankStagePlanBo.BalanceItem.builder().type("REPAIDINTEREST").amount(repaidInterest).build());
                            //原始担保费
                            components.add(BankStagePlanBo.BalanceItem.builder().type("ORI_GUARANTEE_FEE").amount(oriGuaranteeFee).build());
                            //已还担保费
                            components.add(BankStagePlanBo.BalanceItem.builder().type("GUARANTEE_FEE").amount(repaidGuaranteeFee).build());
                            extraParam.put("components", components);
                            stagePlan.setExtraParam(extraParam.toJSONString());
                        }
                    }
                });
                //通过接口同步还款计划给资方
                if (isSyncFund) {
                    pushRepayPlanToFund(stageOrder, stagePlans);
                }
            }
        }
    }

    public void clearDebtInfo(String fund, Long id) {
        stagePlanMapper.clearDebtInfo(fund, id);
    }

    /**
     * 获取loancore 双保费原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private Integer getBnpOriSchAmt_D(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp_D(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getOrigSchdAmt)
                .orElse(0);
    }


    /**
     * 获取loancore 双保费已还担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private Integer getBnpRepaidSchAmt_D(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp_D(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getPaidAmt)
                .orElse(0);
    }


    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private LoanSubBnpNewItemFeign getBnp_D(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getSubBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);
    }


    /**
     * 获取loancore 原始利息
     *
     * @param bnpType
     * @param term
     * @return
     */
    private Integer getBnpOriSchAmtByType(String bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getByBnpType(bnpType, term))
                .map(LoanBnpNewItemFeignV2::getOrigSchdAmt)
                .orElse(0);
    }

    /**
     * 获取loancore 已还利息
     *
     * @param bnpType
     * @param term
     * @return
     */
    private Integer getBnpRepaidSchAmtByType(String bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getByBnpType(bnpType, term))
                .map(LoanBnpNewItemFeignV2::getPaidAmt)
                .orElse(0);
    }


    private LoanBnpNewItemFeignV2 getByBnpType(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);
    }


    private void pushRepayPlanToFund(StageOrder stageOrder, List<StagePlan> stagePlans) {
        String bank = stageOrder.getFund();
        String orderNo = stageOrder.getStageOrderNo();
        String bizSerial = stageOrder.getTransSerial() + "_repayPlan_Sync";
        JSONObject paramJson = new JSONObject();
        paramJson.put("bank", bank);
        paramJson.put("orderNo", orderNo);
        paramJson.put("uid", stageOrder.getUid());
        paramJson.put("bizSerial", bizSerial);
        paramJson.put("stagePlans", stagePlans);
        paramJson.put("stageOrder", stageOrder);
        CommonResult commonResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.REPAY_PLAN_SYNC,
                JSON.toJSONString(paramJson), CommonResult.class);
        if (commonResult != null && StatusEnum.SUCCESS == commonResult.getStatus()) {
            return;
        }
        throw new RuntimeException(orderNo + "同步资方还款计划异常!");
    }
}
