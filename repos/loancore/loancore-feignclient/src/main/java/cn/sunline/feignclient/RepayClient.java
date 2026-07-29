package cn.sunline.feignclient;

import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Resp;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepaymentDetail;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepaymentLoanResult;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.feignclient.config.LoanCoreClientConfig;
import cn.sunline.feignclient.config.RepayIncomeGrayConfig;
import cn.sunline.feignclient.delegator.FeecalculatorEnhanceDelegator;
import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;
import cn.sunline.feignclient.model.tfc.RepayIncomeRespFeign;
import cn.sunline.feignclient.model.tfc.repay.*;
import cn.sunline.feignclient.utils.UidGrayUtil;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款入账
 */
@Service
public class RepayClient {

    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired(required = false)
    private RepayClientV2 repayClientV2;
    @Autowired
    private FeecalculatorEnhanceDelegator feecalculatorDelegator;
    @Autowired
    private LoanCoreClientConfig loanCoreClientConfig;

    private static final String INCOME = "INCOME";

    @Deprecated
    public RepayIncomeRespFeign tfcRepay(RepayIncomeReqFeign req) {
        return repayClientV2.tfcRepay(req);
    }

    public RepayIncomeV2RespFeign repayIncome(RepayIncomeV2ReqFeign req) {
        return repayClientV2.repayIncome(req);
    }

    /**
     * 打包还款入账
     *
     * @param req
     * @return
     */
    public RepayIncomeV2RespFeign packageRepayIncome(PackageRepayIncomeReqFeign req) {
        try {
            RepayIncomeGrayConfig grayConfig = loanCoreClientConfig.getRepayIncomeGrayConfig();
            if (!checkGray(req, grayConfig)) {
                return repayClientV2.packageRepayIncome(req);
            }

            if (grayConfig.getRepayIncomeGrayLog()) {
                String reqJson = JSONObject.toJSONString(req);
                log.info("packageRepayIncome gary req is {}", reqJson);
            }

            // 还款入账基础校验
            this.repayIncomeIde(req);

            List<RepayIncomeV2ReqFeign> repayIncomeV2Reqs = this.buildRepayIncomeReq(req);
            if (CollectionUtils.isNotEmpty(repayIncomeV2Reqs)) {
                List<RepayIncomeV2RespFeign> repayIncomeV2RespList = Lists.newArrayList();
                for (RepayIncomeV2ReqFeign repayIncomeV2Req : repayIncomeV2Reqs) {
                    // 入账试算
                    repayIncomeV2Req.setIncomeTrial(true);
                    RepayIncomeV2RespFeign repayIncomeV2TrialResp = this.repayIncome(repayIncomeV2Req);
                    // 校验入账试算返回结果
                    if (this.checkIncomeTrialResp(repayIncomeV2TrialResp)) {
                        repayIncomeV2RespList.add(repayIncomeV2TrialResp);
                    } else {
                        RepaymentTrialRespV3 repaymentTrialRespV3 = this.incomeTrial(req, repayIncomeV2Req, repayIncomeV2TrialResp);
                        // 还款入账
                        repayIncomeV2Req.setIncomeTrial(false);
                        repayIncomeV2Req.setRepaymentDetails(convertRepayDetail(repaymentTrialRespV3.getRepaymentDetailByDeducts()));
                        repayIncomeV2Req.setRepaymentLoanResults(convertOrderResultMap(repaymentTrialRespV3.getOrderResultMap()));
                        repayIncomeV2Req.setRepaymentLoanResultsNew(this.convertOrderResultMapNew(repaymentTrialRespV3.getOrderResultMap()));
                        RepayIncomeV2RespFeign repayIncomeV2RespFeign = this.repayIncome(repayIncomeV2Req);
                        repayIncomeV2RespList.add(repayIncomeV2RespFeign);
                    }
                }
                RepayIncomeV2RespFeign resp = this.handlerIncomeResp(req, repayIncomeV2RespList);
                if (grayConfig.getRepayIncomeGrayLog()) {
                    String respJson = JSONObject.toJSONString(resp);
                    log.info("packageRepayIncome gary resp is {}", respJson);
                }
                return resp;
            } else {
                String origExtBizOrderId = req.getOrigExtBizOrderId();
                log.warn("repayIncomeV2Reqs is empty by origExtBizOrderId {}", origExtBizOrderId);
                return defaultFailResp();
            }
        } catch (ProcessException e) {
            log.warn("packageRepayIncome gary occur ProcessException", e);
            RepayIncomeV2RespFeign resp = defaultFailResp();
            resp.setRespCode(e.getErrorCode());
            resp.setRespDesc(e.getMessage());
            return resp;
        }

    }

    /**
     * 校验入账试算返回结果，以下两种场景不再处理入账
     * 1. 报错
     * 2. 幂等
     *
     * @param repayIncomeV2Resp
     * @return
     */
    private boolean checkIncomeTrialResp(RepayIncomeV2RespFeign repayIncomeV2Resp) {
        return repayIncomeV2Resp != null && (!RespCode.S_000.name().equals(repayIncomeV2Resp.getRespCode()) || repayIncomeV2Resp.getRepayIdempotent());
    }

    /**
     * 校验uid是否在灰度中
     *
     * @param req
     * @param grayConfig
     * @return
     */
    private boolean checkGray(PackageRepayIncomeReqFeign req, RepayIncomeGrayConfig grayConfig) {
        return grayConfig.getRepayIncomeGraySwitch() && UidGrayUtil.grayV2(grayConfig.getRepayIncomeGrayUidPrefix(), req.getUid());
    }

    /**
     * 处理多次入账结果
     *
     * @param req
     * @param repayIncomeV2RespList
     * @return
     */
    private RepayIncomeV2RespFeign handlerIncomeResp(PackageRepayIncomeReqFeign req, List<RepayIncomeV2RespFeign> repayIncomeV2RespList) {
        if (CollectionUtils.isNotEmpty(repayIncomeV2RespList)) {
            RepayIncomeV2RespFeign resp = new RepayIncomeV2RespFeign();
            resp.setUid(req.getUid());
            RepayIncomeV2RespFeign incomeV2Resp = repayIncomeV2RespList.stream()
                    .filter(repayIncomeV2Resp -> !RespCode.S_000.name().equals(repayIncomeV2Resp.getRespCode()))
                    .findFirst()
                    .orElse(null);
            if (incomeV2Resp != null) {
                resp.setRespCode(incomeV2Resp.getRespCode());
                resp.setRespDesc(incomeV2Resp.getRespDesc());
                resp.setRepayStatus(incomeV2Resp.getRepayStatus());
            } else {
                // 聚合入账结果
                resp.setRespCode(RespCode.S_000.name());
                resp.setRespDesc(RespCode.S_000.getDesc() + "[还款成功]");
                resp.setRepayStatus(RepayIncomeV2Resp.SUCCESS_REPAY_STATUS);
                resp.setSuccessInd(SuccessType.Y.name());
                resp.setIncomeDate(new Date());
                resp.setRepayAmount(repayIncomeV2RespList.stream().mapToInt(RepayIncomeV2RespFeign::getRepayAmount).sum());
                resp.setIncomeAmount(repayIncomeV2RespList.stream().mapToInt(RepayIncomeV2RespFeign::getIncomeAmount).sum());
                resp.setSettleStmtList(repayIncomeV2RespList.stream()
                        .filter(repayIncomeV2Resp -> CollectionUtils.isNotEmpty(repayIncomeV2Resp.getSettleStmtList()))
                        .map(RepayIncomeV2RespFeign::getSettleStmtList).flatMap(Collection::parallelStream).distinct().collect(Collectors.toList()));
                resp.setSettleLoanList(repayIncomeV2RespList.stream()
                        .filter(repayIncomeV2Resp -> CollectionUtils.isNotEmpty(repayIncomeV2Resp.getSettleLoanList()))
                        .map(RepayIncomeV2RespFeign::getSettleLoanList).flatMap(Collection::parallelStream).distinct().collect(Collectors.toList()));
                resp.setSettleTermList(repayIncomeV2RespList.stream()
                        .filter(repayIncomeV2Resp -> CollectionUtils.isNotEmpty(repayIncomeV2Resp.getSettleTermList()))
                        .map(RepayIncomeV2RespFeign::getSettleTermList).flatMap(Collection::parallelStream).distinct().collect(Collectors.toList()));
            }
            return resp;
        } else {
            String origExtBizOrderId = req.getOrigExtBizOrderId();
            log.warn("repayIncomeV2RespList is empty by origExtBizOrderId {}", origExtBizOrderId);
            return defaultFailResp();
        }

    }


    /**
     * 入账试算
     * 1. 调用loancore接口数据校验,并构建试算请求
     * 2. 调用feecalculator入账试算
     *
     * @param req
     * @param repayIncomeV2Req
     * @param repayIncomeV2TrialResp
     * @return
     */
    private RepaymentTrialRespV3 incomeTrial(PackageRepayIncomeReqFeign req, RepayIncomeV2ReqFeign repayIncomeV2Req, RepayIncomeV2RespFeign repayIncomeV2TrialResp) {
        if (repayIncomeV2TrialResp == null
                || repayIncomeV2TrialResp.getRepayIncomeTrial() == null) {
            RespCode.E_000.exception(String.format("流水号:%s,入账试算异常", req.getOrigExtBizOrderId()));
        }
        RepayIncomeTrialFeign repayIncomeTrial = repayIncomeV2TrialResp.getRepayIncomeTrial();
        BillRepaymentTrialReq billRepaymentTrialReq = repayIncomeTrial.getBillRepaymentTrialReq();
        RepaymentTrialReqV3 repaymentTrialReqV3 = repayIncomeTrial.getRepaymentTrialReqV3();
        // 获取入账试算结果
        RepaymentTrialRespV3 repaymentTrialRespV3 = null;
        if (billRepaymentTrialReq != null) {
            // ~ 设置试算场景
            billRepaymentTrialReq.setFlowScene(INCOME);
            billRepaymentTrialReq.setBizSerialNo(req.getOrigExtBizOrderId());
            BillRepaymentTrialResp billRepaymentTrialResp = feecalculatorDelegator.billRepayTrial(billRepaymentTrialReq);
            if (billRepaymentTrialResp != null && CollectionUtils.isNotEmpty(billRepaymentTrialResp.getCouponRepaymentTrialResps())) {
                repaymentTrialRespV3 = billRepaymentTrialResp.getCouponRepaymentTrialResps().stream()
                        .filter(couponRepaymentTrialResp -> repayIncomeV2Req.getRepayCoupon() == null || couponRepaymentTrialResp.getCoupon().getCouponId().equals(repayIncomeV2Req.getRepayCoupon().getCouponId()))
                        .map(CouponRepaymentTrialResp::getRepaymentTrialRespV3)
                        .findFirst().orElse(null);
            }
        }
        if (repaymentTrialReqV3 != null) {
            repaymentTrialReqV3.setFlowScene(INCOME);
            repaymentTrialReqV3.setBizSerialNo(req.getOrigExtBizOrderId());
            repaymentTrialRespV3 = feecalculatorDelegator.repayTrial(repaymentTrialReqV3);
        }
        if (repaymentTrialRespV3 == null || CollectionUtils.isEmpty(repaymentTrialRespV3.getRepaymentDetailByDeducts())) {
            RespCode.E_400.exception(String.format("流水号:%s,入账试算错误", req.getOrigExtBizOrderId()));
        }
        return repaymentTrialRespV3;
    }

    /**
     * 构建默认失败响应
     *
     * @return
     */
    private RepayIncomeV2RespFeign defaultFailResp() {
        RepayIncomeV2RespFeign resp = new RepayIncomeV2RespFeign();
        resp.setRespCode(RespCode.E_400.name());
        resp.setRespDesc(RespCode.E_400.getDesc() + "[还款失败]");
        resp.setSuccessInd(SuccessType.N.name());
        return resp;
    }

    /**
     * 将打包入账请求转化为单次入账请求
     *
     * @param req
     * @return
     */
    private List<RepayIncomeV2ReqFeign> buildRepayIncomeReq(PackageRepayIncomeReqFeign req) {
        List<RepayIncomeV2ReqFeign> repayIncomeV2Reqs = Lists.newArrayList();
        List<PackageRepayIncomeFeign> repayIncomes = req.getRepayIncomes();
        for (PackageRepayIncomeFeign repayIncome : repayIncomes) {
            RepayIncomeV2ReqFeign repayIncomeV2Req = new RepayIncomeV2ReqFeign();
            BeanUtils.copyProperties(repayIncome, repayIncomeV2Req);
            repayIncomeV2Req.setUid(req.getUid());
            repayIncomeV2Req.setOrigExtBizOrderId(req.getOrigExtBizOrderId());
            repayIncomeV2Req.setRepayDate(req.getRepayDate());
            repayIncomeV2Req.setOrderConfigsBoMap(req.getOrderConfigsBoMap());
            repayIncomeV2Req.setRepayExtraInfo(req.getRepayExtraInfo());
            repayIncomeV2Reqs.add(repayIncomeV2Req);
        }
        return repayIncomeV2Reqs;
    }

    /**
     * 还款入账基础校验
     * 1.账单制打包还款订单信息不能为空
     * 2.订单多次入账
     *
     * @param req
     */
    private void repayIncomeIde(PackageRepayIncomeReqFeign req) {
        String origExtBizOrderId = req.getOrigExtBizOrderId();
        // 参数校验
        List<PackageRepayIncomeFeign> repayIncomes = req.getRepayIncomes();
        List<List<String>> billNoGroup = Lists.newArrayList();
        for (PackageRepayIncomeFeign repayIncome : repayIncomes) {
            List<RepayLoanInfo> repayLoanInfos = repayIncome.getRepayLoanInfos();
            List<String> repayStmts = repayIncome.getRepayStmts();
            if (CollectionUtils.isNotEmpty(repayStmts)) {
                if (CollectionUtils.isEmpty(repayLoanInfos)) {
                    RespCode.E_003.exception(String.format("流水号:%s,账单制打包还款订单信息不能为空", origExtBizOrderId));
                }
                billNoGroup.add(repayLoanInfos.stream().map(RepayLoanInfo::getBillNo).distinct().collect(Collectors.toList()));
            }
        }
        List<String> intersection = intersection(billNoGroup);
        if (CollectionUtils.isNotEmpty(intersection)) {
            String intersectionString = intersection.toString();
            log.warn("repay income intersection: {} and origExtBizOrderId {}", intersectionString, origExtBizOrderId);
            RespCode.E_003.exception(String.format("流水号:%s,订单多次入账", origExtBizOrderId));
        }
    }

    /**
     * 多个集合获取交集
     *
     * @param lists
     * @return
     */
    private List<String> intersection(List<List<String>> lists) {
        if (CollectionUtils.isEmpty(lists)) {
            return null;
        }
        // 只有一个集合,没有交集
        if (lists.size() == 1) {
            return null;
        }
        for (int i = 0; i < lists.size(); i++) {
            List<String> temp = lists.get(i);
            // 有多个非空集合，直接挨个交集
            for (int j = i + 1; j < lists.size(); j++) {
                List<String> intersection = Lists.newArrayList();
                intersection.addAll(temp);
                List<String> nextData = lists.get(j);
                intersection.retainAll(nextData);
                if (CollectionUtils.isNotEmpty(intersection)) {
                    return intersection;
                }
            }
        }
        return null;
    }

    /**
     * 试算RepaymentDetailByDeduct对象映射RepaymentDetail
     *
     * @param repaymentDetailByDeducts
     * @return
     */
    private List<RepaymentDetail> convertRepayDetail(List<RepaymentDetailByDeduct> repaymentDetailByDeducts) {
        Gson gson = new Gson();
        return gson.fromJson(gson.toJson(repaymentDetailByDeducts), new TypeToken<List<RepaymentDetail>>() {
        }.getType());
    }

    /**
     * 试算orderResultMap映射为repaymentLoanResultMap
     * @param orderResultMap
     * @return
     */
    private Map<String,RepaymentLoanResult> convertOrderResultMap(Map<String, RepaymentOrderResult> orderResultMap) {
        if(MapUtils.isEmpty(orderResultMap)){
            return Maps.newHashMap();
        }
        return orderResultMap.values().stream()
                .filter(order->Objects.nonNull(order)
                        && (Objects.nonNull(order.getOrderLimitAmt()) || Objects.nonNull(order.getOrderSettleRate())))
                .map(this::convertOrderResult)
                .collect(Collectors.toMap(RepaymentLoanResult::getBillNo, Function.identity()));
    }

    /**
     * 试算orderResultMap映射为repaymentLoanResultMap
     * @param orderResultMap
     * @return
     */
    private Map<String,RepaymentLoanResult> convertOrderResultMapNew(Map<String, RepaymentOrderResult> orderResultMap) {
        if(MapUtils.isEmpty(orderResultMap)){
            return Maps.newHashMap();
        }
        return orderResultMap.values().stream()
                .filter(Objects::nonNull)
                .map(this::convertOrderResult)
                .collect(Collectors.toMap(RepaymentLoanResult::getBillNo, Function.identity()));
    }

    /**
     * 试算orderResult映射为RepaymentLoanResult
     * @param orderResult
     * @return
     */
    private RepaymentLoanResult convertOrderResult(RepaymentOrderResult orderResult){
        return RepaymentLoanResult.builder()
                .billNo(orderResult.getOrderNo())
                .orderSettleRate(orderResult.getOrderSettleRate())
                .orderLimitAmt(orderResult.getOrderLimitAmt())
                .refundAmount(orderResult.getRefundAmount())
                .recalculateStagePlan(orderResult.isRecalculateStagePlan())
                .build();
    }

}
