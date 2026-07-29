package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.bo.RefundTrialBo;
import cn.caijiajia.accountingoperation.common.req.InvoiceCheckReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.StageOrderStatusEnum;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountingoperation.util.RefundTrialMapping;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV2;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.intergration.resp.RespCode;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static cn.sunline.common.OSUtils.logger;

/**
 * 退款试算v2
 * create date: 2020/9/18
 * @author yuzhimin
 */
@Slf4j
@Service
public class RefundOrderTrialV2Service {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private RefundOrderTrialService refundOrderTrialService;

    @Autowired
    private RepayTrialFeignClientV2 repayTrialFeignClientV2;

    @Autowired
    private ProductMappingService productMappingService;

    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;

    /**
     * 单笔订单退款试算（基于核心订单信息）
     *
     * @param orderNo  订单号
     * @param loanInfo 核心系统贷款订单信息
     * @return 退款试算结果，无结果时返回 null
     */
    public RefundTrialBo refundTrial(String orderNo, LoanInfoNewItemFeignV2 loanInfo) {
        List<RefundTrialBo> result = refundTrial(Lists.newArrayList(orderNo),
                Collections.singletonMap(orderNo, loanInfo));
        if (CollectionUtils.isEmpty(result)) {
            log.warn("退款试算结果为空, orderNo:{}", orderNo);
            return null;
        }
        return result.get(0);
    }

    /**
     * 批量订单退款试算（基于核心订单信息）
     * <p>
     * 将 LoanInfoNewItemFeignV2 转换为 RefundTrialOrderV2 请求，
     * 调用费用计算器进行退款试算，并将结果映射为 RefundTrialBo 列表。
     *
     * @param orderNoList 订单号列表
     * @param loanInfoMap 订单号 -> 核心系统贷款订单信息映射
     * @return 退款试算结果列表
     */
    public List<RefundTrialBo> refundTrial(List<String> orderNoList, Map<String, LoanInfoNewItemFeignV2> loanInfoMap) {
        if (CollectionUtils.isEmpty(orderNoList)) {
            return Lists.newArrayList();
        }

        // 请求订单转换
        List<RefundTrialOrderV2> refundTrialOrderV2List = orderNoList.stream()
                .filter(loanInfoMap::containsKey)
                .map(loanInfoMap::get)
                .map(loanInfo -> RefundTrialMapping.INSTANCE.toRefundTrialOrderV2(loanInfo, unifiedParameterFacility))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(refundTrialOrderV2List)) {
            return Lists.newArrayList();
        }

        // 构建请求参数
        RefundTrialReqV2 refundTrialReq = RefundTrialReqV2.builder()
                .repayStageOrders(refundTrialOrderV2List)
                .build();

        // 调用退款试算
        RefundTrialRespV2 refundTrialResp = repayTrialFeignClientV2.refundTrial(refundTrialReq);

        // 退款试算结果转换
        if (refundTrialResp == null || CollectionUtils.isEmpty(refundTrialResp.getOrderRespList())) {
            return Lists.newArrayList();
        }

        return refundTrialResp.getOrderRespList().stream()
                .filter(orderResp -> loanInfoMap.containsKey(orderResp.getOrderNo()))
                .map(orderResp -> RefundTrialMapping.INSTANCE.toRefundTrialBo(loanInfoMap.get(orderResp.getOrderNo()), orderResp))
                .collect(Collectors.toList());
    }

    /**
     * 构建试算结果对象
     * @param orderNos
     * @param refundTrialBos
     * @return
     */
    public List<RefundTrialBo> buildRefundTrialBos(List<String> orderNos, List<RefundTrialBo> refundTrialBos) {
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(StageOrdersReq.builder().orderNo(orderNos).includePlan(true).build());
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            log.warn("请核对订单号{}", JSONObject.toJSONString(orderNos));
            return refundTrialBos;
        }

        List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
        ordersInfoList.removeIf(v -> !v.getLendStatus().equals(StageOrderStatusEnum.PAY_OFF.name()));
        List<RefundTrialOrderV2> refundTrialOrderV2List = Lists.newArrayList();
        for (OrdersInfo v : ordersInfoList) {
            if (CollectionUtils.isEmpty(v.getPlanInfoList())) {
                log.warn("订单中分期为空，请核对订单号{}", v.getOrderNo());
                continue;
            }

            Date settleDate = refundOrderTrialService.getCorrectSettleDate(v);
            BigDecimal annualFeeRate = v.getAnnualFeeRate().divide(new BigDecimal(100), 15, RoundingMode.HALF_UP);
            RefundTrialOrderV2 refundTrialOrderV2 = new RefundTrialOrderV2();
            refundTrialOrderV2.setOrderNo(v.getOrderNo());
            refundTrialOrderV2.setFirstInterestDate(v.getFirstInterestDate());
            refundTrialOrderV2.setAnnualFeeRate(annualFeeRate);
            refundTrialOrderV2.setRepayDate(settleDate);
            refundTrialOrderV2.setTotalStage(v.getStage());
            refundTrialOrderV2.setPrincipal(v.getPrincipal());
            refundTrialOrderV2.setOriginalStagePlans(convertToRepayStagePlanList(v.getPlanInfoList()));
            refundTrialOrderV2.setCalculatorVersion(v.getCalculatorVersion());
            refundTrialOrderV2.setSettleConfigs(v.getSettleConfigs());
            refundTrialOrderV2.setBank(v.getBank());
            refundTrialOrderV2.setAssetId(v.getAssetId());
            refundTrialOrderV2.setProductCd(getProductCd(v));
            refundTrialOrderV2.setRefundedAmount(v.getRefundedAmount());
            boolean isBill = isBilling(v.getProductGroupCd());
            refundTrialOrderV2.setIsBill(isBill);
            refundTrialOrderV2List.add(refundTrialOrderV2);
        }

        RefundTrialReqV2 refundTrialReq = RefundTrialReqV2.builder()
                .repayStageOrders(refundTrialOrderV2List)
                .build();

        //获取退款试算结果
        RefundTrialRespV2 refundTrialResp = repayTrialFeignClientV2.refundTrial(refundTrialReq);
        if (refundTrialResp != null && CollectionUtils.isNotEmpty(refundTrialResp.getOrderRespList())) {
            refundTrialResp.getOrderRespList().forEach(orderResp -> {
                Optional<OrdersInfo> ordersInfoOptional = ordersInfoList.stream()
                        .filter(orderInfo -> orderResp.getOrderNo().equals(orderInfo.getOrderNo()))
                        .findFirst();

                if (!ordersInfoOptional.isPresent()) {
                    log.warn("试算结果中订单号匹配不到,orderResp :【{}】", JSONObject.toJSONString(orderResp));
                    return;
                }

                OrdersInfo ordersInfo = ordersInfoOptional.get();
                Date settleDate = refundOrderTrialService.getCorrectSettleDate(ordersInfo);
                RefundTrialBo refundTrialBo = RefundTrialBo.builder()
                        .orderNo(ordersInfo.getOrderNo())
                        .settleDate(DateUtil.convert2Str(settleDate, Constants.FORMATE2))
                        .uid(ordersInfo.getUid())
                        .bank(ordersInfo.getBank())
                        .assetId(ordersInfo.getAssetId())
                        .createdTime(DateUtil.convert2Str(new Date(), Constants.FORMATE2))
                        .build();

                refundOrderTrialService.setRefundTrialBoValues(refundTrialBo,
                                                               orderResp.getThroughInterestRefundAmount(),
                                                               orderResp.getNotThroughInterestRefundAmount(),
                                                               orderResp.getRefundAmount());
                refundTrialBos.add(refundTrialBo);
            });
        }

        return refundTrialBos;
    }

    /**
     *  对象转化
     * @param planInfoList
     * @return
     */
    private List<RepayStagePlanBo> convertToRepayStagePlanList(List<OrdersInfo.PlanInfo> planInfoList) {
        return planInfoList.stream().map(planInfo -> modelMapper.map(planInfo, RepayStagePlanBo.class))
                .collect(Collectors.toList());
    }

    /**
     * 获取productCd
     * @param v
     * @return
     */
    private String getProductCd(OrdersInfo v) {
       return productMappingService.mapByBusinessTypeAndProduct(BusinessTypeEnum.valueOf(v.getBusinessType()),
                                                                v.getProduct()).getProductCd();
    }


    /**
     * 根据产品代码加载产品
     * @param productGroupCd 产品组代码
     * @return ProductGroup
     */
    public ProductGroup loadProductGroup(String productGroupCd){
        ProductGroup productGroup = unifiedParameterFacility.retrieveParameterObject(productGroupCd, ProductGroup.class);
        if(productGroup == null){
            Checker.throwClientException("参数异常，产品组:[" + productGroup + "]不存在");
        }
        return productGroup;
    }

    /**
     * 是否账单制
     * @param productGroupCd 产品组
     * @return  是否账单制
     */
    public boolean isBilling(String productGroupCd){
        ProductGroup productGroup = loadProductGroup(productGroupCd);
        return isBilling(productGroup);
    }

    /**
     * 是否账单制
     * @param productGroup 产品组
     * @return 是否账单制
     */
    public boolean isBilling(ProductGroup productGroup){
        return ProductGroupType.Z.equals(productGroup.productGroupType);
    }
}
