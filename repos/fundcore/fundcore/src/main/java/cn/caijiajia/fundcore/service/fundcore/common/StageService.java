package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.bo.common.LendSuccessUpdateBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.operations.OperationsService;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundrecon.domain.fundrecon.LendRecon;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

import static cn.caijiajia.fundcore.constant.CommonConstant.KEY_JOIN;


/**
 * @author xubiao
 * @Date 2019.01.22
 */
@Slf4j
@Service
public class StageService {

    @Autowired
    private StageOrderMapper stageOrderMapper;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private Configs configs;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Autowired
    private OperationsService operationsService;
    private static final String NO_NEED_UPDATE_CREDIT_SERIAL_NO = "noNeedUpdateCreditSerialNo";

    /**
     * 根据订单号查询订单信息
     *
     * @param stageOrderNo
     * @return
     */
    public StageOrder queryStageOrderByStageOrderNo(String stageOrderNo) {
        return stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
    }

    /**
     * 保存发送给资方的放款流水号
     *
     * @param bizSerial
     * @param transSerial
     */
    public void saveTransSerialByBizSerial(String bizSerial, String transSerial) {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setTransSerial(transSerial);
        stageOrderService.updateOrderByBizSerial(stageOrder, bizSerial);
    }

    /**
     * 更新订单状态
     *
     * @param stageOrderNo
     * @param stageOrderStatus
     * @param platformLoanNo
     */
    public void updateStageOrder(String stageOrderNo, String stageOrderStatus,
                                 String platformLoanNo, LendTransBo lendTransBo) {
        LendProcessParam lendProcessParam = lendTransBo.getLendProcess();
        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(stageOrderStatus);
        stageOrder.setFundStatus(stageOrderStatus);
        stageOrder.setBizDate(new Date());
        stageOrder.setCreditApplyNo(lendTransBo.getCreditApplyNo());
        if (StringUtils.isNotBlank(platformLoanNo)) {
            stageOrder.setLoanReceiptNo(platformLoanNo);
        }
        if (null != lendProcessParam) {
            stageOrder.setRespInfo(JSONObject.toJSONString(lendProcessParam));
            // 如果授信编号为空，从lendProcessParam获取
            if (StringUtils.isBlank(stageOrder.getCreditApplyNo())) {
                stageOrder.setCreditApplyNo(lendProcessParam.getCreditApplyNo());
            }
        }

        //保存借款的申请号
        if (lendProcessParam.getLendResult() != null
                && !Strings.isNullOrEmpty(lendProcessParam.getLendResult().getApplyNo())) {
            stageOrder.setTransSerial(lendProcessParam.getLendResult().getApplyNo());
        }
        int updateNm = stageOrderService.updateOrderByOrderNo(stageOrder, stageOrderNo);
        if (updateNm != 1) {
            throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, ErrorResponse.DB_UPDATE_ERROR_MSG);
        }
    }

    /**
     * 更新订单信息
     *
     * @param updateBo
     */
    public void updateStageOrderSuccess(LendSuccessUpdateBo updateBo, LendTransBo lendTransBo, LendForm lendForm) {
        LendProcessParam lendProcessParam = lendTransBo.getLendProcess();
        StageOrder orginStageOrder = stageOrderService.getStageOrderBizSerial(lendForm.getBizSerial());

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StageOrderStatus.LENDING.toString());
        stageOrder.setFundStatus(StageOrderStatus.LENDING.toString());
        stageOrder.setBizDate(new Date());
        // 360无需更新  防止流水号被覆盖 (配置内 放款成功后不更新授信流水号, 默认支持)
        boolean noUpdateCreditSerialNo = configs.getBankAssetidList() != null
                && configs.getBankAssetidList().containsKey(NO_NEED_UPDATE_CREDIT_SERIAL_NO)
                && configs.getBankAssetidList().get(NO_NEED_UPDATE_CREDIT_SERIAL_NO).contains(lendTransBo.getBank());
        if (!noUpdateCreditSerialNo) {
            stageOrder.setCreditApplyNo(lendTransBo.getCreditApplyNo());
        }

        //保存借款的借据号
        if (!Strings.isNullOrEmpty(updateBo.getLoanNo())) {
            stageOrder.setLoanReceiptNo(updateBo.getLoanNo());
        }
        //保存借款的申请号
        if (!Strings.isNullOrEmpty(lendProcessParam.getLendResult().getApplyNo())) {
            stageOrder.setTransSerial(lendProcessParam.getLendResult().getApplyNo());
        }
        //保存resp信息
        if (null != lendProcessParam) {
            lendProcessParam.setComUseType(lendForm.getComUseType());
            Date endDate = new Date();
            long custTime = endDate.getTime() - orginStageOrder.getCreatedAt().getTime();
            lendProcessParam.setLendSuccessTime(endDate);
            lendProcessParam.setOrderConsumeTime(custTime);
            stageOrder.setRespInfo(JSONObject.toJSONString(lendProcessParam));
            if (lendProcessParam.getLendResult() != null
                    && lendProcessParam.getLendResult().getActualLendDt() != null) {
                stageOrder.setBizDate(lendProcessParam.getLendResult().getActualLendDt());
            }
            // 资方放款协议号
            if (lendProcessParam.getLendResult() != null
                    && lendProcessParam.getLendResult().getContractNo() != null) {
                stageOrder.setFundAccountNo(lendProcessParam.getLendResult().getContractNo());
            }
        }
        // 如果返回结果中有产品编码则更新到数据库
        if (!Strings.isNullOrEmpty(updateBo.getAssetId())) {
            stageOrder.setAssetId(updateBo.getAssetId());
        }
        if (lendProcessParam.getLendResult().getInterestRate() != null) {
            stageOrder.setInterestRate(lendProcessParam.getLendResult().getInterestRate());
        }

        // 首复借标识
        if (StringUtils.isNotBlank(lendProcessParam.getLendResult().getIsFirstLoan())) {
            stageOrder.setFirstLoanTag(lendProcessParam.getLendResult().getIsFirstLoan());
        }

        setFirstLoanWithLightUltra(lendTransBo, orginStageOrder, stageOrder);

        if (lendProcessParam.getLendResult().getFundInterestRate() != null) {
            //保费切割点落值逻辑特殊处理,这个情况下原setFundInterestRate不落资方返回
            if (configs.getBankAssetidList().containsKey(CommonConstant.POINT_EQUALS_FUND_INTEREST_RATE)
                    && configs.getBankAssetidList().get(CommonConstant.POINT_EQUALS_FUND_INTEREST_RATE).contains(orginStageOrder.getAssetId())) {
                stageOrder.setGuaranteeFeePointcut(lendProcessParam.getLendResult().getFundInterestRate());
            } else {
                stageOrder.setFundInterestRate(lendProcessParam.getLendResult().getFundInterestRate());
            }
        }

        //浮动背后资方名落表
        if (configs.getBankAssetidList().containsKey(CommonConstant.IS_VARIABLE_INTEREST_RATE_BANKS_SAVE)
                && configs.getBankAssetidList().get(CommonConstant.IS_VARIABLE_INTEREST_RATE_BANKS_SAVE).contains(orginStageOrder.getAssetId())) {
            FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(orginStageOrder.getFund(), orginStageOrder.getAssetId());
            BigDecimal comprehensiveCapitalCost = Optional.ofNullable(lendConfig)
                    .map(FundConfigLendConfig::getFundBasicConfigModule)
                    .map(FundBasicConfigModule::getPeriodAmountMapping)
                    .orElseGet(Collections::emptyList)
                    .stream()
                    .map(PeriodAmountMapping::getComprehensiveCapitalCost)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(new BigDecimal("0"));
            StageOrder orginStageOrderOrgin= stageOrderService.getStageOrderWithBLOBBizSerial(lendForm.getBizSerial());
            JSONObject stageExtend = JSONObject.parseObject(orginStageOrderOrgin.getExtend());
            stageExtend.put(CommonConstant.VARIABLE_INTEREST_BANK_CODE, lendProcessParam.getLendResult().getVariableBankCode());
            stageExtend.put(CommonConstant.VARIABLE_INTEREST_BANK_NAME, lendProcessParam.getLendResult().getVariableBankName());
            //资金配置中心获取
            stageExtend.put(CommonConstant.COMPREHENSIVE_CAPITAL_COST, comprehensiveCapitalCost);
            stageOrder.setExtend(stageExtend.toJSONString());
        }

        //资方联合贷标记落扩展字段extend
        if (lendProcessParam.getLendResult().getUniteFlag() != null) {
            StageOrder stageOrder1 = stageOrderService.getStageOrderWithBLOBBizSerial(lendForm.getBizSerial());
            JSONObject stageExtend1 = JSONObject.parseObject(stageOrder1.getExtend());
            stageExtend1.put(CommonConstant.FUND_UNION_FLAG, "1".equals(lendProcessParam.getLendResult().getUniteFlag()));
            stageOrder.setExtend(stageExtend1.toJSONString());
        }

        int updateNm = stageOrderService.updateOrderByOrderNo(stageOrder, updateBo.getOrderNo());
        if (updateNm != 1) {
            throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, ErrorResponse.DB_UPDATE_ERROR_MSG);
        }
    }

    /**
     * 处理轻资产修单时的首复借逻辑
     *  1.只处理轻资产的修单流程
     *  2.如果原订单的首复借标识不为空,直接返回
     *  3.找到对应的放款文件数据赋值首复借标识
     *  4.这里无需判断资方,因为不依赖资方打标的会在后置流程自动打标
     * @param lendTransBo bo
     */
    private void setFirstLoanWithLightUltra(LendTransBo lendTransBo, StageOrder originStageOrder, StageOrder updateStageOrder) {
        try {
            if (!lendTransBo.isLightOrderFixProcess() ){
                return;
            }
            if (Objects.nonNull(updateStageOrder.getFirstLoanTag())){
                log.info("stageNo: {}, 首复借标识不为空,无需处理", originStageOrder.getStageOrderNo());
                return;
            }
            LendRecon lendRecon = operationsService.getLendReconByStageOrder(originStageOrder);
            if (Objects.isNull(lendRecon)){
                log.info("没找到对应的放款文件数据: {}, 不处理", originStageOrder.getStageOrderNo());
                return;
            }
            log.info("setFirstLoanWithLightUltra getFirstLoanTag, new: {}", lendRecon.getFirstLoanTag());
            updateStageOrder.setFirstLoanTag(String.valueOf(lendRecon.getFirstLoanTag()));
        } catch (Exception e) {
            log.warn("setFirstLoanWithLightUltra error", e);
        }
    }

    /**
     * 根据订单号查询还款计划列表
     *
     * @param stageOrderNo
     * @return
     */
    public List<StagePlan> queryStagePlansByStageOrderNo(String stageOrderNo) {
        return stagePlanService.listStagePlanByStageNoAsc(stageOrderNo);
    }

    /**
     * 根据订单号删除还款计划
     *
     * @param stageOrderNo
     */
    public void deleteStagePlansByStageOrderNo(String stageOrderNo) {
        stagePlanService.deletePlansByOrderNo(stageOrderNo);
    }

    /**
     * 批量插入还款计划
     *
     * @param stagePlanList
     */
    public void batchInsertStagePlan(List<StagePlan> stagePlanList) {
        stagePlanService.insertStagePlanSelective(stagePlanList);
    }


    public StageOrder getStageOrderLoanReceiptNo(String loanReceiptNo) {
        return stageOrderService.getStageOrderLoanReceiptNo(loanReceiptNo);

    }


    /**
     * 查询放款状态订单信息
     *
     * @param hbStatus
     * @return
     */
    public List<StageOrder> queryStageOrderByUid(String uid, List<String> hbStatus) {
        return stageOrderService.getOrderByUidAndHbStatus(uid, hbStatus);
    }

    /**
     * 查询用户放款状态订单信息
     * @Author: wwy
     * @Date: 2025/4/21 16:36:39
     * @Params: [uid, fundStatus]
     * @Return: List<StageOrder>
     */
    public List<StageOrder> queryStageOrderByUidAndFundStatus(String uid, List<String> fundStatus) {
        return stageOrderService.getOrderByUidAndFundStatus(uid, fundStatus);
    }

    public List<StageOrder> querySuccessStageOrdersByUid(String uid) {
        return stageOrderService.getOrderByUidAndHbStatus(uid, Arrays.asList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name()));
    }

    /**
     * 查询放款状态订单信息
     *
     * @param
     * @return
     */
    public List<StageOrder> querySuccessOrderByUid(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria()
                .andFundStatusIn(Arrays.asList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name()))
                .andUidEqualTo(uid)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stageOrderExample.setOrderByClause("created_at desc");
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public void updatePlanByExampleSelective(StagePlan stagePlan, StagePlanExample example) {
        stagePlanService.updateStagePlanSelective(stagePlan, example);
    }

    public void updateFirstLoanTagByStageOrderNo(String stageOrderNo, String firstLoanTag) {
        StageOrder order = new StageOrder();
        order.setFirstLoanTag(firstLoanTag);
        stageOrderService.updateOrderByOrderNo(order, stageOrderNo);
    }

    public void saveTransSerialByBizSerialByFund(String bizSerial, String transSerial, String bank, Map<String, Object> facts) {
        String creditType = facts.containsKey(DecisionInputConstant.CREDIT_TYPE) ? (String) facts.get(DecisionInputConstant.CREDIT_TYPE) : null;
        bizSerial = creditType == null ? bizSerial : bizSerial + KEY_JOIN + creditType;
        StageOrder stageOrder = new StageOrder();
        stageOrder.setTransSerial(transSerial);
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andBizSerialEqualTo(bizSerial).andFundEqualTo(bank);
        stageOrderMapper.updateByExampleSelective(stageOrder, stageOrderExample);
    }


    /**
     * 根据stageOrderNo更新订单fundAccountNo
     *
     * @param fundAccountNo fundAccountNo
     * @param stageOrderNo 订单号
     */
    public void updateStageOrderByFundAccountNo(String fundAccountNo, String stageOrderNo) {
        StageOrder order = new StageOrder();
        order.setFundAccountNo(fundAccountNo);
        stageOrderService.updateOrderByOrderNo(order, stageOrderNo);
    }

}
