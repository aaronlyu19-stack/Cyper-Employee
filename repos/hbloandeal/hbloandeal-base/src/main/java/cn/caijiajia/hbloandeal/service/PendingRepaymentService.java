package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.DarkPeriodBo;
import cn.caijiajia.hbloandeal.bo.OrderInfo;
import cn.caijiajia.hbloandeal.bo.RepayLimitConf;
import cn.caijiajia.hbloandeal.bo.configs.OrderGrayConf.OrderGrayScene;
import cn.caijiajia.hbloandeal.bo.repay.RepayOrderBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.repay.RepayDictService;
import cn.caijiajia.hbloandeal.service.translog.TransLogCoreService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.ExceptionUtils;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.GetStageOrdersReq;
import cn.caijiajia.loan.common.req.order.GetStageOrdersResp;
import cn.caijiajia.loan.common.req.repay.RepayTrialReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.PointEnum;
import cn.caijiajia.loanproduct.common.constant.RepayTypeEnum;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.loanproduct.common.constant.StagePlanStatus;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.REPAY_ANY_REPAY_ERROR_CODE;

/**
 * Created by zhangzhiwei on 17/8/15.
 */
@Service
@Slf4j
public class PendingRepaymentService {

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private CommonService commonService;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private TransLogCoreService transLogCoreService;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private ExceptionUtils exceptionUtils;

    @Autowired
    private LoanFeignClientProxy loanRepayDelegator;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private RepayDictService repayDictService;

    public Integer getTotalStage(String bank, String orderNo) {
        //临时修复，非FOCUS_LOAN的都先走BG查询（理论上轻资产走docking查询，重资产走loan），目前先修复有问题的，后期调整
        if (commonService.isSeamless(bank)) {
            BankStageOrderBo bankGatewayOrder = getStageOrderFromBankGatewayDowngrading(bank, orderNo);
            return bankGatewayOrder == null ? null : bankGatewayOrder.getTotalStage();
        } else {
            GetStageOrdersReq getStageOrdersReq = new GetStageOrdersReq();
            getStageOrdersReq.setOrderNo(orderNo);
            getStageOrdersReq.setIncludePlan(false);
            getStageOrdersReq.setUid(ParameterThreadLocal.getUid());
            GetStageOrdersResp loanOrder = JSONObject.parseObject(JSONObject.toJSONString(loanRepayDelegator.getStageOrders(
                    getStageOrdersReq.getUid(),
                    getStageOrdersReq.getOrderNo(),
                    null,
                    getStageOrdersReq.getCreationSerial(),
                    getStageOrdersReq.getIncludePlan(),
                    getStageOrdersReq.getAccountNo(),
                    getStageOrdersReq.getStatuses(),
                    getStageOrdersReq.getIncludeCardNo(),
                    getStageOrdersReq.getChannel()

            )), GetStageOrdersResp.class);
            return loanOrder.getOrderInfoList().get(0).getStage();
        }
    }


    /**
     * 到bankGateWay查询订单信息
     *
     * @param bank
     * @param orderNo
     * @return
     */
    public BankStageOrderBo getStageOrderFromBankGateway(String bank, String orderNo) {
        try {
            String assetId = transLogService.getAssetIdByOrderNo(orderNo);
            GetStageOrderReq stageOrderReq = GetStageOrderReq.builder()
                    .bank(bank)
                    .orderNo(orderNo)
                    .uid(ParameterThreadLocal.getUid())
                    .assetId(assetId).build();
            return bankGatewayProxyService.getStageOrder(stageOrderReq);
        } catch (Exception e) {
            if (exceptionUtils.isClientException(e)) {
                throw new CjjClientException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG, e);
            } else {
                throw new CjjServerException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG, e);
            }
        }
    }


    private BankStageOrderBo getStageOrderFromBankGatewayDowngrading(String bank, String orderNo) {
        try {
            // 无缝模式的订单
            return getStageOrderFromBankGateway(bank, orderNo);
        } catch (Exception e) {
            log.warn("从bg获取订单详情失败，进入降级逻辑", e);
        }
        return null;
    }


    /**
     * 根据分期号查询订单分期
     *
     * @param stageNo
     * @param stagePlans
     * @return
     */
    public BankStagePlanBo getSamePlanByStageNo(Integer stageNo, List<BankStagePlanBo> stagePlans) {
        for (BankStagePlanBo planBo : stagePlans) {
            if (stageNo.equals(planBo.getStageNo())) {
                return planBo;
            }
        }
        return null;
    }


    /**
     * 获取订单是否灰度
     *
     * @return
     */
    public OrderGrayScene orderIsGrrayFromConf(String assetId, String bank) {
        OrderGrayScene orderGray = null;
        Map<String, OrderGrayScene> orderGayConf = configs.getOrderGrayConf().getOrderGay();
        if (StringUtils.isNotBlank(assetId)) {
            orderGray = orderGayConf.get(assetId);
        }
        if (orderGray == null && StringUtils.isNotBlank(bank)) {
            orderGray = orderGayConf.get(bank);
        }
        return orderGray;
    }


    /**
     * 置灰判断
     *
     * @param repayList     待还分期/订单
     * @param repayTypeEnum 还款类型（按分期，按订单）
     * @return map key-订单号，value-还款订单信息
     */
    public Map<String, RepayOrderBo> setGray(List<String> repayList, RepayTypeEnum repayTypeEnum) {
        Map<String, RepayOrderBo> map = buildRepayOrderBo(repayList, repayTypeEnum);
        Iterator<Map.Entry<String, RepayOrderBo>> entries = map.entrySet().iterator();
        Map<String, String> repayLimitMsg = Maps.newHashMap();
        while (entries.hasNext()) {
            Map.Entry<String, RepayOrderBo> entry = entries.next();
            RepayOrderBo repayOrderBo = entry.getValue();
            List<RepayOrderBo.RepayStagePlanBo> grayList = Lists.newArrayList();
            //根据资方判断是否有首期日限制
            boolean isLimit = firstRepayLimit(entry.getKey(), repayOrderBo.getBank(), repayLimitMsg);

            String assetId = transLogService.getAssetIdByOrderNo(entry.getKey());
            repayOrderBo.setAssetId(assetId);
            OrderGrayScene orderGrayConf = orderIsGrrayFromConf(assetId, repayOrderBo.getBank());

            if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(entry.getKey()))) {
                repayOrderBo.setProduct("ANY_REPAY");
            }

            if (cn.caijiajia.loanutil.enums.ProductEnum.ANY_REPAY.name().equals(repayOrderBo.getProduct())) {
                String repayAnyAssetId = assetId == null ? null : assetId + "_" + cn.caijiajia.loanutil.enums.ProductEnum.ANY_REPAY;
                String repayAnybank = repayOrderBo.getBank() == null ? null : repayOrderBo.getBank() + "_" + cn.caijiajia.loanutil.enums.ProductEnum.ANY_REPAY;
                isLimit = firstRepayLimit(entry.getKey(), repayAnybank, repayLimitMsg);
                orderGrayConf = orderIsGrrayFromConf(repayAnyAssetId, repayAnybank);
                if (orderGrayConf == null) {
                    orderGrayConf = OrderGrayScene.builder()
                            .allClear(true)
                            .clearContainExceed(true)
                            .clearEarlyOnlyLastPlan(true)
                            .clearExceedOnlyLastPlan(true)
                            .clearExpireOnlyLastPlan(true)
                            .clearNotContainExceed(true)
                            .clearOnlyContainExceed(true)
                            .earlyRepay(true)
                            .exceedRepay(true)
                            .expireRepay(true)
                            .multiRepayContainExceed(true)
                            .multiRepayNotContainExceed(true)
                            .multiRepayOnlyExceed(true)
                            .build();
                }
            }
            // 黑暗期判断
            DarkPeriodBo darkPeriod = commonService.isDarkPeriod(repayOrderBo.getBank(), PointEnum.REPAY);

            for (int i = 0; repayOrderBo.getPlanList() != null && i < repayOrderBo.getPlanList().size(); i++) {
                RepayOrderBo.RepayStagePlanBo repayStagePlanBo = repayOrderBo.getPlanList().get(i);
                if (isLimit || darkPeriod.getDarkPeriod()) {
                    //如果有首期还款日限制间隔全部置灰，黑暗期全部置灰
                    repayLimit(isLimit, darkPeriod, repayLimitMsg, repayStagePlanBo, grayList);
                } else {
                    //按分期进行置灰逻辑判断
                    setGrayByStagePlan(repayStagePlanBo, orderGrayConf, repayOrderBo, grayList);
                }
            }
            repayOrderBo.setGrayPlanList(grayList);
        }
        return map;
    }

    /**
     * 还款限制
     *
     * @param isLimit          首期日限制
     * @param darkPeriod       黑暗期
     * @param repayLimitMsg    首期日限制返回信息
     * @param repayStagePlanBo 待还分期信息
     * @param grayList         置灰分期
     * @return 是否置灰
     */
    public void repayLimit(boolean isLimit, DarkPeriodBo darkPeriod, Map<String, String> repayLimitMsg, RepayOrderBo.RepayStagePlanBo repayStagePlanBo, List<RepayOrderBo.RepayStagePlanBo> grayList) {
        if (isLimit) {
            //首期日限制
            repayStagePlanBo.setMsg(repayLimitMsg.get("message"));
            repayStagePlanBo.setCode(ErrorResponseConstants.REPAY_LIMIT_CODE);
        } else if (darkPeriod.getDarkPeriod()) {
            //黑暗期
            repayStagePlanBo.setMsg(darkPeriod.getMessage());
            repayStagePlanBo.setCode(ErrorResponseConstants.DARK_PERIOD_CODE);
        }
        grayList.add(repayStagePlanBo);
    }

    /**
     * 首期还款日间隔限制，根据资方来抓取配置进行判断
     *
     * @param orderNo       订单号
     * @param bank          资金方
     * @param repayLimitMsg 限制提示话术
     * @return 是否置灰
     */
    public boolean firstRepayLimit(String orderNo, String bank, Map<String, String> repayLimitMsg) {
        boolean isLimit = false;
        RepayLimitConf repayLimit = configs.getRepayLimit().get(bank);
        if (repayLimit != null) {
            StageOrderInfoResp stageOrder = loanOrderFeignClient.getStageOrder(orderNo, ParameterThreadLocal.getUid());
            Date interestDate = stageOrder.getFirstInterestDate();
            Date limitRepayDate = DateUtil.plusDay(interestDate, repayLimit.getLimitDate());
            if (DateUtils.truncatedCompareTo(new Date(), limitRepayDate, Calendar.DATE) <= 0) {
                isLimit = true;
                repayLimitMsg.put("message", repayLimit.getMessage());
            }
        }
        return isLimit;
    }

    /**
     * 判断分期置灰逻辑
     *
     * @param repayStagePlanBo 期次信息
     * @param orderGrayConf    置灰配置
     * @param repayOrderBo     待还订单信息
     * @param grayList         置灰分期
     * @return 是否置灰
     */
    public void setGrayByStagePlan(RepayOrderBo.RepayStagePlanBo repayStagePlanBo, OrderGrayScene orderGrayConf, RepayOrderBo repayOrderBo, List<RepayOrderBo.RepayStagePlanBo> grayList) {
        if (orderGrayConf != null
                || (StageOrderStatus.WRITING_OFF.name().equals(repayOrderBo.getLendStatus())
                || StageOrderStatus.WRITE_OFF.name().equals(repayOrderBo.getLendStatus())
                || StageOrderStatus.SOLD.name().equals(repayOrderBo.getLendStatus()))) {
            if (StagePlanStatus.THIRD_PAYING.name().equals(repayStagePlanBo.getStatus())) {
                repayStagePlanBo.setCode(ErrorResponseConstants.REPAY_THIRD_PAYING_CODE);
                repayStagePlanBo.setMsg(ErrorResponseConstants.REPAY_THIRD_PAYING_MSG);
                grayList.add(repayStagePlanBo);
            } else if (repayOrderBo.isClear()) {
                //结清
                clear(repayStagePlanBo, orderGrayConf, repayOrderBo, grayList);
            } else if (repayOrderBo.isMultiRepay()) {
                //多期还款
                multiRepay(repayStagePlanBo, orderGrayConf, repayOrderBo, grayList);
            } else {
                //单期还款
                singleRepay(repayOrderBo, repayStagePlanBo, orderGrayConf, grayList);
            }
        }
    }

    /**
     * 单期还款置灰判断
     *
     * @param repayStagePlanBo 待还分期信息
     * @param orderGrayConf    置灰配置
     * @param grayList         置灰分期
     * @return 是否置灰
     */
    public void singleRepay(RepayOrderBo repayOrderBo, RepayOrderBo.RepayStagePlanBo repayStagePlanBo, OrderGrayScene orderGrayConf, List<RepayOrderBo.RepayStagePlanBo> grayList) {
        Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(repayStagePlanBo.getRepaymentDate())).getDays();
        if (days < 0) {
            //单期逾期还款
            if (orderGrayConf.getExceedRepay() != null && orderGrayConf.getExceedRepay()) {
                repayStagePlanBo.setMsg(ErrorResponseConstants.EXCEED_REPAY_MSG);
                repayStagePlanBo.setCode(ErrorResponseConstants.EXCEED_REPAY_CODE);
                grayList.add(repayStagePlanBo);
            }
        } else if (days == 0) {
            //单期当期还款
            if (orderGrayConf.getExpireRepay() != null && orderGrayConf.getExpireRepay()) {
                repayStagePlanBo.setMsg(ErrorResponseConstants.EXPIRE_REPAY_MSG);
                repayStagePlanBo.setCode(ErrorResponseConstants.EXPIRE_REPAY_CODE);
                grayList.add(repayStagePlanBo);
            }
        } else {
            //单期提前还款
            String errorMsg = lpFunctions.getCurrentPlanNotInTimeMsg(LPUtils.nvl(repayOrderBo.getAssetId(), repayOrderBo.getBank()));
            boolean flag = (orderGrayConf.getEarlyRepay() != null && orderGrayConf.getEarlyRepay()) || allowSingleEarlyRepay(orderGrayConf, days);
            if (flag) {
                repayStagePlanBo.setMsg(errorMsg);
                repayStagePlanBo.setCode(ErrorResponseConstants.EARLY_REPAY_CODE);
                if (cn.caijiajia.loanutil.enums.ProductEnum.ANY_REPAY.name().equals(repayOrderBo.getProduct())) {
                    repayStagePlanBo.setMsg(repayDictService.getRepayCheckDictItem(REPAY_ANY_REPAY_ERROR_CODE));
                    repayStagePlanBo.setCode(REPAY_ANY_REPAY_ERROR_CODE);
                }
                grayList.add(repayStagePlanBo);
            }
        }
    }

    /**
     * 多期还款置灰判断
     *
     * @param repayStagePlanBo 待还分期信息
     * @param repayOrderBo     待还订单信息
     * @param orderGrayConf    置灰配置
     * @param grayList         置灰分期
     * @return 是否置灰
     */
    public void multiRepay(RepayOrderBo.RepayStagePlanBo repayStagePlanBo, OrderGrayScene orderGrayConf, RepayOrderBo repayOrderBo, List<RepayOrderBo.RepayStagePlanBo> grayList) {
        Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(repayStagePlanBo.getRepaymentDate())).getDays();
        String earlyRepayMsg = configs.getAssetLiteEarlyRepayMsg().get(repayOrderBo.getAssetId()) != null ? configs.getAssetLiteEarlyRepayMsg().get(repayOrderBo.getAssetId()).getEarlyClear() : ErrorResponseConstants.EARLY_REPAY_MSG;
        //击中后只亮第一期，第一个待还分期不置灰，包含逾期时，逾期之外置灰
        if (repayOrderBo.getExceedPlanList() == null) {
            //不包含逾期多期还款
            if (orderGrayConf.getMultiRepayNotContainExceed() != null && orderGrayConf.getMultiRepayNotContainExceed() && !repayStagePlanBo.getPlanNo().equals(repayOrderBo.getFirstRepayPlanNo())) {
                repayStagePlanBo.setMsg(earlyRepayMsg);
                repayStagePlanBo.setCode(ErrorResponseConstants.EARLY_REPAY_CODE);
                if (cn.caijiajia.loanutil.enums.ProductEnum.ANY_REPAY.name().equals(repayOrderBo.getProduct())) {
                    repayStagePlanBo.setCode(REPAY_ANY_REPAY_ERROR_CODE);
                    repayStagePlanBo.setMsg(repayDictService.getRepayCheckDictItem(REPAY_ANY_REPAY_ERROR_CODE));
                }
                grayList.add(repayStagePlanBo);
            }
        } else if (repayOrderBo.getExceedPlanList() != null && repayOrderBo.getPlanList().size() == repayOrderBo.getExceedPlanList().size()) {
            //只包含逾期多期还款
            if (orderGrayConf.getMultiRepayOnlyExceed() != null && orderGrayConf.getMultiRepayOnlyExceed() && !repayStagePlanBo.getPlanNo().equals(repayOrderBo.getFirstRepayPlanNo())) {
                repayStagePlanBo.setMsg(ErrorResponseConstants.EXCEED_REPAY_MSG);
                repayStagePlanBo.setCode(ErrorResponseConstants.EXCEED_REPAY_CODE);
                grayList.add(repayStagePlanBo);
            }
        } else {
            //包含逾期多期还款
            if (orderGrayConf.getMultiRepayContainExceed() != null && orderGrayConf.getMultiRepayContainExceed() && days >= 0) {
                repayStagePlanBo.setMsg(ErrorResponseConstants.EXCEED_REPAY_FIRST_MSG);
                repayStagePlanBo.setCode(ErrorResponseConstants.EXCEED_REPAY_FIRST_CODE);
                grayList.add(repayStagePlanBo);
            }
        }
    }

    /**
     * 结清还款置灰判断
     *
     * @param repayStagePlanBo 待还分期信息
     * @param repayOrderBo     待还订单信息
     * @param orderGrayConf    置灰配置
     * @param grayList         置灰分期
     * @return 是否置灰
     */
    public void clear(RepayOrderBo.RepayStagePlanBo repayStagePlanBo, OrderGrayScene orderGrayConf, RepayOrderBo repayOrderBo, List<RepayOrderBo.RepayStagePlanBo> grayList) {
        if (orderGrayConf != null) {
            String earlyRepayMsg = configs.getAssetLiteEarlyRepayMsg().get(repayOrderBo.getAssetId()) != null ? configs.getAssetLiteEarlyRepayMsg().get(repayOrderBo.getAssetId()).getEarlyClear() : ErrorResponseConstants.EARLY_CLEAR_MSG;
            if (repayOrderBo.getPlanList().size() == 1) {
                //只剩最后一期
                clearOnlyLastPlan(repayStagePlanBo, orderGrayConf, grayList, earlyRepayMsg);
            } else if (repayOrderBo.getExceedPlanList() == null) {
                //击中后只需置灰最后一期
                //不包含逾期结清
                if (orderGrayConf.getClearNotContainExceed() != null && orderGrayConf.getClearNotContainExceed() && repayStagePlanBo.getPlanNo().equals(repayOrderBo.getLastPlanNo())) {
                    repayStagePlanBo.setMsg(earlyRepayMsg);
                    repayStagePlanBo.setCode(ErrorResponseConstants.EARLY_CLEAR_CODE);
                    grayList.add(repayStagePlanBo);
                }
            } else if (repayOrderBo.getExceedPlanList() != null && repayOrderBo.getPlanList().size() == repayOrderBo.getExceedPlanList().size()) {
                //只包含逾期结清
                if (orderGrayConf.getClearOnlyContainExceed() != null && orderGrayConf.getClearOnlyContainExceed() && repayStagePlanBo.getPlanNo().equals(repayOrderBo.getLastPlanNo())) {
                    repayStagePlanBo.setMsg(earlyRepayMsg);
                    repayStagePlanBo.setCode(ErrorResponseConstants.EARLY_CLEAR_CODE);
                    grayList.add(repayStagePlanBo);
                }
            } else {
                //包含逾期结清
                if (orderGrayConf.getClearContainExceed() != null && orderGrayConf.getClearContainExceed() && repayStagePlanBo.getPlanNo().equals(repayOrderBo.getLastPlanNo())) {
                    repayStagePlanBo.setMsg(ErrorResponseConstants.EXCEED_REPAY_FIRST_MSG);
                    repayStagePlanBo.setCode(ErrorResponseConstants.EXCEED_REPAY_FIRST_CODE);
                    grayList.add(repayStagePlanBo);
                }
            }
        }
        //核销数据置灰
        if (StageOrderStatus.WRITING_OFF.name().equals(repayOrderBo.getLendStatus())
                || StageOrderStatus.WRITE_OFF.name().equals(repayOrderBo.getLendStatus())
                || StageOrderStatus.SOLD.name().equals(repayOrderBo.getLendStatus())) {
            repayStagePlanBo.setMsg(ErrorResponseConstants.SOLD_MSG);
            repayStagePlanBo.setCode(ErrorResponseConstants.SOLD_CODE);
            grayList.add(repayStagePlanBo);
        }

    }

    /**
     * 只有最后一期结清还款置灰判断
     *
     * @param repayStagePlanBo 待还分期信息
     * @param orderGrayConf    置灰配置
     * @param grayList         置灰分期
     * @param earlyRepayMsg    提示信息
     * @return 是否置灰
     */
    public void clearOnlyLastPlan(RepayOrderBo.RepayStagePlanBo repayStagePlanBo, OrderGrayScene orderGrayConf, List<RepayOrderBo.RepayStagePlanBo> grayList, String earlyRepayMsg) {
        Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(repayStagePlanBo.getRepaymentDate())).getDays();
        if (days > 0) {
            boolean isCheckEarlyRepayDay = false;
            if (orderGrayConf.getClearNotContainExceed() != null && orderGrayConf.getClearNotContainExceed()) {
                isCheckEarlyRepayDay = allowSingleEarlyRepay(orderGrayConf, days);
            }
            boolean flag = (orderGrayConf.getClearEarlyOnlyLastPlan() != null && orderGrayConf.getClearEarlyOnlyLastPlan()) || isCheckEarlyRepayDay;
            if (flag) {
                repayStagePlanBo.setMsg(earlyRepayMsg);
                repayStagePlanBo.setCode(ErrorResponseConstants.EARLY_CLEAR_CODE);
                grayList.add(repayStagePlanBo);
            }
        } else if (days == 0) {
            if (orderGrayConf.getClearExpireOnlyLastPlan() != null && orderGrayConf.getClearExpireOnlyLastPlan()) {
                repayStagePlanBo.setMsg(earlyRepayMsg);
                repayStagePlanBo.setCode(ErrorResponseConstants.EARLY_CLEAR_CODE);
                grayList.add(repayStagePlanBo);
            }
        } else {
            if (orderGrayConf.getClearExceedOnlyLastPlan() != null && orderGrayConf.getClearExceedOnlyLastPlan()) {
                repayStagePlanBo.setMsg(earlyRepayMsg);
                repayStagePlanBo.setCode(ErrorResponseConstants.EARLY_CLEAR_CODE);
                grayList.add(repayStagePlanBo);
            }
        }
    }


    /**
     * 返回待还订单信息
     *
     * @param repayList     待还订单/分期
     * @param repayTypeEnum 还款类型（按分期，按订单）
     * @return key-订单，value-待还订单信息
     */
    public Map<String, RepayOrderBo> buildRepayOrderBo(List<String> repayList, RepayTypeEnum repayTypeEnum) {
        Map<String, RepayOrderBo> map = Maps.newHashMap();

        //按订单还款
        if (RepayTypeEnum.REPAY_ORDER.equals(repayTypeEnum)) {
            for (String orderNo : repayList) {
                RepayOrderBo repayOrderBo = RepayOrderBo.builder()
                        .orderNo(orderNo)
                        .isClear(true)
                        .isMultiRepay(false)
                        .build();
                buildStagePlanBoByOrder(orderNo, repayOrderBo);

                map.put(orderNo, repayOrderBo);
            }
        } else {
            for (String planNo : repayList) {
                buildStagePlanBoByStage(planNo, map);
            }
        }
        return map;
    }

    /**
     * 分期信息
     *
     * @param planNo 订单号
     * @param map    待还订单信息
     */
    public void buildStagePlanBoByStage(String planNo, Map<String, RepayOrderBo> map) {
        RepayOrderBo repayOrderBo;
        RepayOrderBo.RepayStagePlanBo repayStagePlanBo;
        StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(planNo);
        Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanResp.getRepaymentDate())).getDays();

        //待还分期信息
        if (map.get(stagePlanResp.getOrderNo()) != null) {
            repayOrderBo = map.get(stagePlanResp.getOrderNo());
            repayOrderBo.setMultiRepay(true);
            List<RepayOrderBo.RepayStagePlanBo> planList = repayOrderBo.getPlanList();
            repayStagePlanBo = RepayOrderBo.RepayStagePlanBo.builder()
                    .planNo(stagePlanResp.getStagePlanNo())
                    .repaymentDate(stagePlanResp.getRepaymentDate())
                    .msg("")
                    .build();
            planList.add(repayStagePlanBo);
        } else {
            List<RepayOrderBo.RepayStagePlanBo> planList = Lists.newArrayList();
            repayStagePlanBo = RepayOrderBo.RepayStagePlanBo.builder()
                    .planNo(stagePlanResp.getStagePlanNo())
                    .repaymentDate(stagePlanResp.getRepaymentDate())
                    .msg("")
                    .build();
            planList.add(repayStagePlanBo);
            repayOrderBo = RepayOrderBo.builder()
                    .bank(stagePlanResp.getBank())
                    .orderNo(stagePlanResp.getOrderNo())
                    .isClear(false)
                    .isMultiRepay(false)
                    .planList(planList)
                    .build();
            repayOrderBo.setFirstRepayPlanNo(stagePlanResp.getStagePlanNo());
            map.put(stagePlanResp.getOrderNo(), repayOrderBo);
        }
        //最后一期
        if (stagePlanResp.getStageTotal().equals(stagePlanResp.getStageNo())) {
            repayOrderBo.setClear(true);
            repayOrderBo.setMultiRepay(false);
            repayOrderBo.setLastPlanNo(repayStagePlanBo.getPlanNo());
        }

        if (days < 0) {
            List<RepayOrderBo.RepayStagePlanBo> exceedPlanList = repayOrderBo.getExceedPlanList() == null ? Lists.<RepayOrderBo.RepayStagePlanBo>newArrayList() : repayOrderBo.getExceedPlanList();
            exceedPlanList.add(repayStagePlanBo);
            repayOrderBo.setExceedPlanList(exceedPlanList);
        }

        if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(stagePlanResp.getOrderNo()))) {
            List<RepayOrderBo.RepayStagePlanBo> repayStagePlanBoList = Lists.newArrayList();
            repayStagePlanBoList.add(repayStagePlanBo);
            repayStagePlanBo.setBorrowRepayAmountBo(getBorrowRepayAmountBo(repayStagePlanBoList));
        }
    }

    /**
     * 订单待还分期信息
     *
     * @param orderNo      订单号
     * @param repayOrderBo 待还订单信息
     */
    public void buildStagePlanBoByOrder(String orderNo, RepayOrderBo repayOrderBo) {
        Map<String, Object> ordersResp = loanDelegator.getOrders(ParameterThreadLocal.getUid(), null, orderNo, "true");
        List<OrdersInfo> orders = JSON.parseArray(JSONObject.toJSONString(ordersResp.get("orderInfoList")), OrdersInfo.class);
        OrderInfo orderInfo = JSON.parseObject(JSON.toJSONString(orders.get(0)), OrderInfo.class);
        repayOrderBo.setBank(orderInfo.getBank());
        repayOrderBo.setLendStatus(orderInfo.getLendStatus());
        List<RepayOrderBo.RepayStagePlanBo> notExceedPlanList = Lists.newArrayList();
        //遍历订单的分期
        for (OrderInfo.PlanInfo planResp : orderInfo.getPlanInfoList()) {
            if (StagePlanStatus.LENDING.name().equals(planResp.getLendStatus()) ||
                    StagePlanStatus.THIRD_PAYING.name().equals(planResp.getLendStatus())
                    //核销数据筛选条件
                    || StagePlanStatus.WRITE_OFF.name().equals(planResp.getLendStatus())
                    || StagePlanStatus.WRITING_OFF.name().equals(planResp.getLendStatus())
                    || StagePlanStatus.SOLD.name().equals(planResp.getLendStatus())) {
                Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(planResp.getRepaymentDate())).getDays();
                repayOrderBo.setClear(true);
                List<RepayOrderBo.RepayStagePlanBo> planList = repayOrderBo.getPlanList() == null ? Lists.<RepayOrderBo.RepayStagePlanBo>newArrayList() : repayOrderBo.getPlanList();
                List<RepayOrderBo.RepayStagePlanBo> exceedPlanList = repayOrderBo.getExceedPlanList() == null ? Lists.<RepayOrderBo.RepayStagePlanBo>newArrayList() : repayOrderBo.getExceedPlanList();
                RepayOrderBo.RepayStagePlanBo repayStagePlanBo = RepayOrderBo.RepayStagePlanBo.builder()
                        .planNo(planResp.getStagePlanNo())
                        .repaymentDate(planResp.getRepaymentDate())
                        .msg("")
                        .status(planResp.getLendStatus())
                        .build();
                planList.add(repayStagePlanBo);
                repayOrderBo.setPlanList(planList);
                //订单逾期
                if (days < 0) {
                    exceedPlanList.add(repayStagePlanBo);
                    repayOrderBo.setExceedPlanList(exceedPlanList);
                } else {
                    notExceedPlanList.add(repayStagePlanBo);
                }
                if (orderInfo.getStage().equals(planResp.getStageNo())) {
                    repayOrderBo.setLastPlanNo(planResp.getStagePlanNo());
                }
                if (repayOrderBo.getFirstRepayPlanNo() == null) {
                    repayOrderBo.setFirstRepayPlanNo(planResp.getStagePlanNo());
                }
            }
        }

        if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo))) {
            RepayOrderBo.BorrowRepayAmountBo exceedBorrowRepayAmountBo = getBorrowRepayAmountBo(repayOrderBo.getExceedPlanList());
            RepayOrderBo.BorrowRepayAmountBo earlyBorrowRepayAmountBo = getBorrowRepayAmountBo(notExceedPlanList);
            Integer reduceInterestAmount = 0;
            Integer realRepayAmount = 0;
            if (exceedBorrowRepayAmountBo != null) {
                reduceInterestAmount += exceedBorrowRepayAmountBo.getReduceInterestAmount();
                realRepayAmount += exceedBorrowRepayAmountBo.getRealRepayAmount();
            }
            if (earlyBorrowRepayAmountBo != null) {
                reduceInterestAmount += earlyBorrowRepayAmountBo.getReduceInterestAmount();
                realRepayAmount += earlyBorrowRepayAmountBo.getRealRepayAmount();
            }
            repayOrderBo.setBorrowRepayAmountBo(RepayOrderBo.BorrowRepayAmountBo.builder()
                    .reduceInterestAmount(reduceInterestAmount)
                    .realRepayAmount(realRepayAmount)
                    .build());
        }

    }

    private RepayOrderBo.BorrowRepayAmountBo getBorrowRepayAmountBo(List<RepayOrderBo.RepayStagePlanBo> planList) {
        List<String> repayList = Lists.newArrayList();
        RepayOrderBo.BorrowRepayAmountBo borrowRepayAmountBo = null;
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(planList)) {
            for (RepayOrderBo.RepayStagePlanBo repayStagePlanBo : planList) {
                repayList.add(repayStagePlanBo.getPlanNo());
            }
            Integer earlySettleFee = 0;
            RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                    .uid(ParameterThreadLocal.getUid())
                    .stagePlanNoList(repayList)
                    .build();
            RepayTrialResp repayTrialResp = null;
            try {
                repayTrialResp = loanRepayDelegator.repayInfoTrial(repayTrialReq);
                if (repayTrialResp != null && org.apache.commons.collections4.CollectionUtils.isNotEmpty(repayTrialResp.getPlanRepayTrialList())) {
                    for (RepayTrialResp.PlanRepayTrial planRepayTrial : repayTrialResp.getPlanRepayTrialList()) {
                        if (planRepayTrial.getEarlySettleFee() != null && planRepayTrial.getEarlySettleFee() > 0) {
                            earlySettleFee += planRepayTrial.getEarlySettleFee();
                        }
                    }
                    borrowRepayAmountBo = RepayOrderBo.BorrowRepayAmountBo.builder()
                            .realRepayAmount(repayTrialResp.getRepayAmount())
                            .reduceInterestAmount(repayTrialResp.getTotalAmount() - repayTrialResp.getRepayAmount() + earlySettleFee)
                            .build();
                }
            } catch (Exception e) {
                log.warn("获取还款试算接口异常");
            }
        }
        return borrowRepayAmountBo;
    }

    /**
     * 判断单期提前是否超过配置提前的天数
     *
     * @param orderGrayConf 置灰配置
     * @param days          提前天数
     * @return 是否超过配置天数
     */
    public boolean allowSingleEarlyRepay(OrderGrayScene orderGrayConf, Integer days) {
        boolean flag = false;
        if (orderGrayConf.getEarlyRepayLimitDays() != null
                && days.compareTo(orderGrayConf.getEarlyRepayLimitDays()) > 0) {
            flag = true;
        }
        return flag;
    }

}
