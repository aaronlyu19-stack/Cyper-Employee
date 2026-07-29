package cn.caijiajia.accountingoperation.service.manualdeduct.enjoy;

import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentStagePlanV3;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.CouponRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV3;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 还享花-试算-sevice
 * @author: xiajiyun
 * @createDate: 2021-12-10 11:21 上午
 */
@Service
@Slf4j
public class EnjoyTrialService {

    public static final String RE_BIZBLOW_GRAY_STAGE = "STAGE";
    public static final String RE_BIZBLOW_GRAY_STMT = "BILL";

    /**
     * 还款试算流程控制
     */
    public static final String REPAY_V4_GRAY_FLAG = "GRAY_FLAG";
    public static final String REPAY_V4_GRAY_FLAG_VAL = "V4_FLOW";

    @Autowired
    private RepayTrialFeignClientV3 repayTrialFeignClientV3;
    @Autowired
    private Configs configs;

    /**
     * 还享花-试算
     *
     * @param uid
     * @param stmtNoList    账单号
     * @param repayAmount   还款金额，可不传
     * @param orderInfoList
     * @return
     */
    private BillRepaymentTrialResp billRepayTrial(String uid, List<String> stmtNoList, Integer repayAmount, List<TrailOrderInfo> orderInfoList) {
        Checker.checkAndThrowException(StringUtils.isBlank(uid), "试算, uid必传");
        Checker.checkAndThrowException(CollectionUtils.isEmpty(stmtNoList), "试算，账单号必传");

        BillRepaymentTrialReq req = new BillRepaymentTrialReq();
        req.setRepayDate(new Date());
        req.setTrialType(TrialTypeEnum.BY_BILL);
        req.setUid(uid);
        req.setStmtNos(stmtNoList);
        if (IntegerUtil.nullToZeroInt(repayAmount) > 0) {
            req.setTrialType(TrialTypeEnum.BY_AMOUNT);
            req.setRepayAmount(repayAmount);
        }
        if (CollectionUtils.isNotEmpty(orderInfoList)) {
            List<RepaymentOrderV3> orderList = getOrderList(orderInfoList, uid);
            req.setOrderList(orderList);
        }
/*******************************************还款试算灰度临时代码，全开后废弃*************************************************/
        JSONObject extraInfo = getRepayTrialGrayV4(uid, true);
        req.setExtraInfo(extraInfo);
/*******************************************还款试算灰度临时代码，全开后废弃*************************************************/
        log.info("billRepayTrial req = {}", JSON.toJSONString(req));
        return repayTrialFeignClientV3.billRepayTrial(req);
    }

    /**
     * 还款试算V4灰度标识
     * @param uid
     * @param isBill
     * @return
     */
    public JSONObject getRepayTrialGrayV4(String uid, boolean isBill) {
        boolean grayFlag = isGray(uid, isBill);
        JSONObject extraInfo = null;
        if (grayFlag) {
            extraInfo = new JSONObject();
            extraInfo.put(REPAY_V4_GRAY_FLAG, REPAY_V4_GRAY_FLAG_VAL);
        }
        return extraInfo;
    }

    /**
     * 试算V4灰度判断
     * @param uid
     * @param isBill
     * @return
     */
    private boolean isGray(String uid, boolean isBill) {
        Map<String, List<String>> reBizFlowGrayByUid = configs.getReBizFlowGrayConfigByUid();

        if (MapUtils.isEmpty(reBizFlowGrayByUid)) {
            return false;
        }
        List<String> uidGrayList;
        if (isBill) {
            uidGrayList = reBizFlowGrayByUid.get(RE_BIZBLOW_GRAY_STMT);
        } else {
            uidGrayList = reBizFlowGrayByUid.get(RE_BIZBLOW_GRAY_STAGE);
        }
        if (uidGrayList == null) {
            return false;
        }
        return uidGrayList.stream().anyMatch(uid::startsWith);
    }

    /**
     * 获取试算订单信息
     *
     * @param orderInfoList
     * @param uid
     * @return
     */
    private List<RepaymentOrderV3> getOrderList(List<TrailOrderInfo> orderInfoList, String uid) {
        Map<String, List<TrailOrderInfo>> collect = orderInfoList.stream().collect(Collectors.groupingBy(TrailOrderInfo::getOrderNo));
        return collect.entrySet().stream().map(entry -> {
            RepaymentOrderV3 repaymentOrderV3 = new RepaymentOrderV3();
            repaymentOrderV3.setOrderNo(entry.getKey());
            repaymentOrderV3.setUid(uid);
            List<RepaymentStagePlanV3> repaymentStagePlanV3List = entry.getValue().stream().map(trailOrderInfo ->
                    RepaymentStagePlanV3.builder()
                            .stagePlanNo(trailOrderInfo.getStagePlanNo())
                            .stageNo(trailOrderInfo.getStageNo())
                            .build()).collect(Collectors.toList());
            repaymentOrderV3.setRepayStagePlanList(repaymentStagePlanV3List);
            return repaymentOrderV3;
        }
        ).collect(Collectors.toList());
    }


    /**
     * 处理试算返回信息
     *
     * @param uid
     * @param stmtNoList 账单号
     * @param repayAmount 还款金额，非必传
     * @return
     */
    public List<EnjoyTrailBO> handleBillRepayTrial(String uid, List<String> stmtNoList, Integer repayAmount, List<TrailOrderInfo> orderInfoList) {
        if(repayAmount != null && repayAmount == 0){
            throw new CjjClientException(9999, "还享花-还款试算金额不能为0");
        }
        List<EnjoyTrailBO> resultList = new ArrayList<>();
        BillRepaymentTrialResp billRepaymentTrialResp = billRepayTrial(uid, stmtNoList, repayAmount, orderInfoList);
        List<CouponRepaymentTrialResp> couponRepaymentTrialResps = billRepaymentTrialResp.getCouponRepaymentTrialResps();
        if (CollectionUtils.isNotEmpty(couponRepaymentTrialResps)) {
            for (CouponRepaymentTrialResp couponRepaymentTrialResp : couponRepaymentTrialResps) {
                RepaymentTrialRespV3 repaymentTrialRespV3 = couponRepaymentTrialResp.getRepaymentTrialRespV3();
                List<RepaymentDetailByDeduct> repaymentDetailByDeducts = repaymentTrialRespV3.getRepaymentDetailByDeducts();
                for (RepaymentDetailByDeduct repaymentDetailByDeduct : repaymentDetailByDeducts) {
                    List<IncomeOrderTrialFeign> repaymentOrderInfos = repaymentDetailByDeduct.getRepaymentOrderInfos();
                    for (IncomeOrderTrialFeign incomeOrderTrialFeign : repaymentOrderInfos) {
                        List<IncomePlanTrialFeign> incomePlanTrialList = incomeOrderTrialFeign.getIncomePlanTrialList();
                        for (IncomePlanTrialFeign incomePlanTrialFeign : incomePlanTrialList) {
                            EnjoyTrailBO enjoyTrailBO = new EnjoyTrailBO();
                            enjoyTrailBO.setStmtNo(incomePlanTrialFeign.getStmtNo());
                            enjoyTrailBO.setAmount(incomePlanTrialFeign.getAmount());
                            enjoyTrailBO.setRepayAmount(incomePlanTrialFeign.getRepayAmount());
                            enjoyTrailBO.setOrderNo(incomeOrderTrialFeign.getBillNo());
                            enjoyTrailBO.setTermId(incomePlanTrialFeign.getTermId());
                            enjoyTrailBO.setTermNo(Integer.parseInt(incomePlanTrialFeign.getTermNo()));

                            Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap = incomePlanTrialFeign.getAdjustAmountInfoMap();
                            // 成分明细
                            enjoyTrailBO.setLeftPrincipal(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.PRINCIPAL.name()));
                            // 本次入账后成分剩余应还金额
                            enjoyTrailBO.setLeftPrincipalAfterRepay(bnpValueV3ByPostLeftValue(adjustAmountInfoMap, ComponentsEnum.PRINCIPAL.name()));

                            enjoyTrailBO.setLeftFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.FEE.name()));
                            enjoyTrailBO.setLeftWarrantyFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.WARRANTY_FEE.name()));
                            enjoyTrailBO.setLeftEarlySettleFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.EARLY_SETTLE_FEE.name()));
                            enjoyTrailBO.setLeftLateFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.LATE_FEE.name()));
                            enjoyTrailBO.setLeftPentyFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.INTEREST.name()));
                            enjoyTrailBO.setLeftCompFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.COMPOUND_INTEREST.name()));
                            enjoyTrailBO.setLeftAmcFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.AMC_FEE.name()));
                            // 子成分明细
                            Map<String, AdjustAmountInfoBoFeign> subAdjustAmountInfoMap = incomePlanTrialFeign.getSubAdjustAmountInfoMap();
                            enjoyTrailBO.setInLeftWarrantyFee(subNnpValueV3(subAdjustAmountInfoMap, SubComponentsEnum.WARRANTY_FEE_IN));
                            enjoyTrailBO.setOutLeftWarrantyFee(subNnpValueV3(subAdjustAmountInfoMap, SubComponentsEnum.WARRANTY_FEE_OUT));
                            resultList.add(enjoyTrailBO);
                        }
                    }
                }
            }
        }
        log.info("handleBillRepayTrial resp = {}", JSON.toJSONString(resultList));
        return resultList;
    }

    private Integer bnpValueV3(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoBoFeignMap, String bnp) {
        AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = adjustAmountInfoBoFeignMap.get(bnp);
        return adjustAmountInfoBoFeign == null ? null : adjustAmountInfoBoFeign.getRepayValue();
    }


    /**
     * 双保费成分
     * @param adjustAmountInfoBoFeignMap
     * @param bnp
     * @return
     */
    private Integer subNnpValueV3(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoBoFeignMap, SubComponentsEnum bnp){
        if(adjustAmountInfoBoFeignMap == null){
            return null;
        }
        AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = adjustAmountInfoBoFeignMap.get(bnp.name());
        return adjustAmountInfoBoFeign == null?null:adjustAmountInfoBoFeign.getRepayValue();
    }

    /**
     * 取postLeftValue
     * @param adjustAmountInfoBoFeignMap
     * @param bnp
     * @return
     */
    private Integer bnpValueV3ByPostLeftValue(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoBoFeignMap,String bnp){
        if(adjustAmountInfoBoFeignMap == null){
            return null;
        }
        AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = adjustAmountInfoBoFeignMap.get(bnp);
        return adjustAmountInfoBoFeign == null ? null : adjustAmountInfoBoFeign.getPostLeftValue();
    }


}
