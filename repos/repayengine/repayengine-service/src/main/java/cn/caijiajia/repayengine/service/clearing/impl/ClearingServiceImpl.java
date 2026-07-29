package cn.caijiajia.repayengine.service.clearing.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.SplitProfitsTrialV2Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.SplitProfitsTrialV3Req;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v2.SplitProfitsTrialV2Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitAmountV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitProfitsTrialV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StageOrderV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StagePlanV3Resp;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.FeeClearingClient;
import cn.caijiajia.repayengine.client.feign.FundWallClient;
import cn.caijiajia.repayengine.client.wrapper.AmcCompanyWrapper;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.dto.ClearingReqParam;
import cn.caijiajia.repayengine.service.clearing.repository.IClearingBillRepository;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.util.ClearingBillRecordBuilder;
import cn.caijiajia.repayengine.service.clearing.util.SplitProfitBuilder;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/8
 */
@Slf4j
@Service
public class ClearingServiceImpl implements IClearingService {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private FeeClearingClient feeClearingClient;

    @Autowired
    private IClearingBillRepository clearingBillRepository;

    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private FundWallClient fundWallClient;

    /**
     * 三方分账试算，及试算结果持久化
     * 注：支持一个DeductBill中有多个stageOrder
     *
     * @return 返回是否需要分账
     */
    @Override
    public boolean calcShareInfoV3MultiOrder(List<StageOrderWrapper> stageOrderWrapperList, Map<String, StageOrderContext> stageOrderContextMap, DeductBill deductBill, List<DeductBillStageOrderComponent> stageOrderComponentList) {
        SplitProfitsTrialV3Req v3Req = SplitProfitBuilder.buildSplitProfitsTrialV3ReqMultiOrder(stageOrderWrapperList, stageOrderContextMap, deductBill, stageOrderComponentList);
        SplitProfitsTrialV3Resp v3Resp = feeClearingClient.splitProfitsTrialV3(v3Req);
        List<ClearingBill> clearingBillList = ClearingBillRecordBuilder.buildClearingBillV3List(deductBill, v3Req, v3Resp);
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return false;
        }
        insertBatch(clearingBillList);
        return true;
    }

    /**
     * 三方分账试算，及试算结果持久化
     * 注：支持一个DeductBill中有多个stageOrder
     * 一个repaymentBillHandleForDcp中只有一个deduct_bill
     *
     * @param repaymentBillHandleForDcp
     * @param stageOrderContextMap
     * @return
     */
    @Override
    public boolean calcShareInfoByMultiOrder(RepaymentBillHandleForDcp repaymentBillHandleForDcp, Map<String, StageOrderContext> stageOrderContextMap, DeductBill deductBill, Date repayDate) {
        SplitProfitsTrialV3Req v3Req = SplitProfitBuilder.buildSplitProfitsTrialV3ReqMultiOrder(repaymentBillHandleForDcp, stageOrderContextMap, deductBill,repayDate);
        SplitProfitsTrialV3Resp v3Resp = feeClearingClient.splitProfitsTrialV3(v3Req);
        List<ClearingBill> clearingBillList = ClearingBillRecordBuilder.buildClearingBillV3List(deductBill, v3Req, v3Resp);
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return false;
        }
        insertBatch(clearingBillList);
        return true;
    }


    /**
     * 分账金额计算
     * @param repayTrialBill 客账试算明细
     * @param deductBill 扣款单明细
     * @return 是否完成分账计算
     */
    @Override
    public boolean calcShareAmount(RepayTrialBill repayTrialBill, DeductBill deductBill) {
        if (repayTrialBill.getTrialResultAmount().intValue() != deductBill.getDeductAmount()) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg(), deductBill.getDeductBillNo()));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
        //从客账试算结果取出订单分期明细
        List<RepayTrialV3Resp.StageOrderRepayComponent> stageOrderRepayComponentList = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList();
        //只能有一个订单，多订单场景不会进到此逻辑。
        if (CollectionUtils.isEmpty(stageOrderRepayComponentList) || stageOrderRepayComponentList.size() > 1) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg(), deductBill.getDeductBillNo()));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
        //取出分期
        List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayCompentList = stageOrderRepayComponentList.stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream).collect(Collectors.toList());
        //订单号
        String stageOrderNo = stagePlanRepayCompentList.get(0).getStageOrderNo();
        //期次列表
        List<Integer> stageNos = stagePlanRepayCompentList.stream()
                .map(RepayTrialV3Resp.StagePlanRepayComponent::getStageNo).distinct().collect(Collectors.toList());
        //构建资方试算请求
        CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                .bank(deductBill.getAssetBank().name())
                .orderNo(stageOrderNo)
                .uid(deductBill.getUid())
                .stageNoList(stageNos)
                .repayLiftToken(deductBill.getRepayApplyNo())
                .build();
        //提前结清时添加特定标识
        if(BooleanUtils.isTrue(repayTrialBill.getEarlySettle())){
            Map<String, Object> extMap = Maps.newHashMap();
            extMap.put("settle",true);
            req.setExt(extMap);
        }
        //发起资方试算请求
        CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);
        //响应结果校验
        if (resp.getRepayAmount() == null || resp.getRepayAmount() <= 0 ) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
        }
        //资方分账金额
        Integer bankAmount = Math.min(deductBill.getDeductAmount(),resp.getRepayAmount());

        //构建分账结果
        Map<String, Integer> clearingAmountResult = Maps.newHashMap();
        clearingAmountResult.put(ShareCodeEnum.BANK.name(),bankAmount);
        //四方分账时特殊处理
        if(CommonConst.SPLIT_PROFITS_TYPE_FOUR_PARTY.equals(deductBill.fetchExtInfo().getSplitProfitsType())){
            // 三方分金额 = 扣的钱 - 资方实际分的钱，若没钱了则设置0
            int thirdActualAmount = Math.max(deductBill.getDeductAmount() - bankAmount, 0);
            clearingAmountResult.put(ShareCodeEnum.THIRD_PARTY.name(),thirdActualAmount);
        }
        //创建清分单
        ClearingBill clearingBill = ClearingBillRecordBuilder.buildClearingBill(deductBill, stageOrderNo, clearingAmountResult);
        //清分单落库
        insertBatch(Lists.newArrayList(clearingBill));
        return true;
    }

    /**
     * 合作方扣款分账金额计算
     * @param deductBill 扣款单
     * @param repayTrialBill 试算明细
     * @return 是否完成分账计算
     */
    @Override
    public boolean calcPartnerShareAmount(DeductBill deductBill,RepayTrialBill repayTrialBill) {
        //从客账试算结果取出订单分期明细
        List<RepayTrialV3Resp.StageOrderRepayComponent> stageOrderRepayComponentList = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList();
        //只能有一个订单，多订单场景不会进到此逻辑。
        if (CollectionUtils.isEmpty(stageOrderRepayComponentList) || stageOrderRepayComponentList.size() > 1) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg(), deductBill.getDeductBillNo()));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }

        //获取AMC机构费率
        AmcCompanyWrapper amcCompanyInfo = fundWallClient.getAmcCompanyInfo(deductBill.fetchExtInfo().getPartnerCode());
        //响应结果校验
        if (amcCompanyInfo.getProfitSharingRatio1() == null || amcCompanyInfo.getProfitSharingRatio1().compareTo(BigDecimal.ZERO) <= 0) {
            throw REExceptionUtils.newServerException(ErrorCode.RPC_RESPONSE_ERROR,"AMC缺少费率配置");
        }

        //构建分账结果
        Map<String, Integer> clearingAmountResult = calShareAmount(BigDecimal.valueOf(deductBill.getDeductAmount()),amcCompanyInfo);
        //创建清分单
        ClearingBill clearingBill = ClearingBillRecordBuilder.buildClearingBill(deductBill, stageOrderRepayComponentList.get(0).getStageOrderNo(), clearingAmountResult);
        //清分单落库
        insertBatch(Lists.newArrayList(clearingBill));
        return true;
    }

    /**
     * 分账金额计算，AMC费率1不能为空，AMC费率2可空
     * 资方金额 = 总金额 * （1 - AMC费率1 - AMC费率2）
     * 三方金额 = 总金额 * AMC费率2
     * @param deductAmount 扣款总金额
     * @param amcCompanyInfo AMC机构信息
     * @return 分账金额
     */
    private Map<String, Integer> calShareAmount(BigDecimal deductAmount, AmcCompanyWrapper amcCompanyInfo) {
        Map<String, Integer> clearingAmountResult = Maps.newHashMap();
        clearingAmountResult.put(ShareCodeEnum.THIRD_PARTY.name(),0);
        BigDecimal bankRatio = BigDecimal.ONE.subtract(amcCompanyInfo.getProfitSharingRatio1());
        //如果存在费率2，计算费率2分账金额
        if (amcCompanyInfo.getProfitSharingRatio2() != null && amcCompanyInfo.getProfitSharingRatio2().compareTo(BigDecimal.ZERO) > 0) {
            int retio2Amount = deductAmount.multiply(amcCompanyInfo.getProfitSharingRatio2()).setScale(0, RoundingMode.HALF_UP).intValue();
            //费率2分账金额为三方金额
            clearingAmountResult.put(ShareCodeEnum.THIRD_PARTY.name(), retio2Amount);

            bankRatio = bankRatio.subtract(amcCompanyInfo.getProfitSharingRatio2());
        }
        if(bankRatio.compareTo(BigDecimal.ZERO) < 0){
            throw REExceptionUtils.newServerException(ErrorCode.RPC_RESPONSE_ERROR,"AMC费率配置异常");
        }
        //计算出bank金额
        int bankAmount = deductAmount.multiply(bankRatio).setScale(0, RoundingMode.HALF_UP).intValue();
        //费率1计算出应分金额
        clearingAmountResult.put(ShareCodeEnum.BANK.name(),bankAmount);
        return clearingAmountResult;
    }


    /**
     * 三方分账试算，及试算结果持久化
     * 注：暂只支持一个repaymentBill中只有一个借款订单，一个repaymentBill中只有一个DeductBill
     *
     * @return 返回是否需要分账
     */
    @Override
    public boolean calcShareInfoV3(List<StageOrderWrapper> stageOrderWrapperList, RepayTrialBill repayTrialBill, DeductBill deductBill, List<DeductBillStageOrderComponent> stageOrderComponentList, Date repayDate) {
        SplitProfitsTrialV3Req v3Req = SplitProfitBuilder.buildSplitProfitsTrialV3Req(stageOrderWrapperList, repayTrialBill, deductBill, stageOrderComponentList,repayDate);
        SplitProfitsTrialV3Resp v3Resp = feeClearingClient.splitProfitsTrialV3(v3Req);
        List<ClearingBill> clearingBillList = ClearingBillRecordBuilder.buildClearingBillV3List(deductBill, v3Req, v3Resp);
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return false;
        }
        insertBatch(clearingBillList);
        return true;
    }

    /**
     * 三方分账试算，及试算结果持久化
     * 注：暂只支持一个repaymentBill中只有一个借款订单，一个repaymentBill中只有一个DeductBill
     *
     * @return 返回是否需要分账
     */
    @Override
    public boolean calcShareInfoV4(RepayTrialBill repayTrialBill, DeductBill deductBill) {
        SplitProfitsTrialV3Req v3Req = SplitProfitBuilder.buildSplitProfitsTrialReq(repayTrialBill, deductBill);
        SplitProfitsTrialV3Resp v3Resp = feeClearingClient.splitProfitsTrialV3(v3Req);
        List<ClearingBill> clearingBillList = ClearingBillRecordBuilder.buildClearingBillV3List(deductBill, v3Req, v3Resp);
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return false;
        }
        insertBatch(clearingBillList);
        return true;
    }

    /**
     * 暂只支持一个repaymentBill中只有一个借款订单
     *
     * @return 返回是否需要分账
     */
    @Override
    public boolean calcShareInfo(RepayApplyBo repayApplyBo, BaseRepaymentBill repaymentBill, ClearingReqParam reqParam) {
        SplitProfitsTrialV2Req v2Req = SplitProfitBuilder.buildSplitProfitsTrialV2Req(repayApplyBo, repaymentBill, reqParam);
        SplitProfitsTrialV2Resp v2Resp = feeClearingClient.splitProfitsTrial(v2Req);
        List<ClearingBill> clearingBillList = ClearingBillRecordBuilder.buildClearingBillList(repaymentBill, v2Req, v2Resp);
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return false;
        }
        insertBatch(clearingBillList);
        return true;
    }

    @Override
    public List<ClearingBill> selectByRepaymentBill(String repaymentBillNo) {
        // TODO 替换方案
        // this.selectByRepaymentBillList(Lists.newArrayList(repaymentBillNo));
        return clearingBillRepository.selectList(Lists.newArrayList(repaymentBillNo));
    }

    @Override
    public List<ClearingBill> selectByRepaymentBillList(List<String> repaymentBillNoList) {
        return clearingBillRepository.selectList(repaymentBillNoList);
    }

    @Override
    public boolean calcShareInfoV3ForVh300(RepayTrialBill repayTrialBill, DeductBill deductBill, List<StagePlanItem> stagePlanItemList) {
        SplitProfitsTrialV3Req v3Req = SplitProfitBuilder.buildSplitProfitsTrialV3ReqFor300(repayTrialBill, deductBill, stagePlanItemList);
        SplitProfitsTrialV3Resp v3Resp = feeClearingClient.splitProfitsTrialV3(v3Req);
        List<ClearingBill> clearingBillList = ClearingBillRecordBuilder.buildClearingBillV3List(deductBill, v3Req, v3Resp);
        Integer actualAmount = v3Resp.getStageOrderV3Resps().stream()
                .map(StageOrderV3Resp::getStagePlanV3Resps)
                .flatMap(Collection::stream).map(StagePlanV3Resp::getSplitAmounts)
                .flatMap(Collection::stream).filter(item -> "BANK".equals(item.getShareCode()))
                .mapToInt(SplitAmountV3Resp::getDueAmount)
                .sum();
        deductBill.fetchExtInfo().setDueShareAmount(actualAmount);
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return false;
        }
        insertBatch(clearingBillList);
        return true;
    }



    private void insertBatch(List<ClearingBill> clearingBillList) {
        try {
            clearingBillRepository.insertBatch(clearingBillList);
        } catch (DuplicateKeyException e) {
            RE_LOG.warn(e, LogPayLoad.of("分账单clearingBill持久化发生异常，插入重复，已忽略", clearingBillList));
        } catch (IllegalArgumentException e) {
            RE_LOG.error(e, LogPayLoad.of("分账单clearingBill持久化发生异常", clearingBillList));
            throw e;
        }
    }
}
