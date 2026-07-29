package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.defaults.handle.equity.GetEquityUseUrlHandlerService;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryV2HandlerService;
import cn.caijiajia.channelcore.entity.entity.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryRightOrderRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryRightOrderResponse;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lianting
 * @date 2025/0715 16:50
 */
@RestFulHandler(name = "dxmQueryPrimeOrder", describe = "【接口】度小满权益订单查询接口")
public class DxmQueryPrimeOrderHandler extends AbsRestFulHandlerService<DxmQueryRightOrderRequest, DxmQueryRightOrderResponse> {
    @Autowired
    private LendQueryV2HandlerService lendQueryV2HandlerService;
    @Autowired
    private GetEquityUseUrlHandlerService getEquityUseUrlHandlerService;
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public void verifyParameter(DxmQueryRightOrderRequest request) throws BizException {
        LendQueryRequest lendQueryRequest = new LendQueryRequest();
        lendQueryRequest.setUserId(request.getUserId());
        lendQueryRequest.setChannelEquityOrderNo(request.getPrimeOrderId());
        lendQueryV2HandlerService.verifyParameter(lendQueryRequest);
    }

    @Override
    public DxmQueryRightOrderResponse handle(DxmQueryRightOrderRequest request) throws ServiceException {
        LendQueryRequest lendQueryRequest = new LendQueryRequest();
        lendQueryRequest.setUserId(request.getUserId());
        lendQueryRequest.setChannelEquityOrderNo(request.getPrimeOrderId());
        LendOrderExt lendOrderExt = lendBasicService.queryExtByChannelEquityOrderNoAndChannel(request.getPrimeOrderId(), HttpReqContextLocal.getChannel());
        if (lendOrderExt == null) {
            throw new BizException("订单不存在");
        }
        lendQueryRequest.setThirdOrderNo(lendOrderExt.getSerial());
        LendQueryResponse lendQueryResponse = lendQueryV2HandlerService.handle(lendQueryRequest);
        EquityOrderInfoVO equityOrderInfo = lendQueryResponse.getEquityOrderInfo();
        return getDxmQueryRightOrderResponse(equityOrderInfo);
    }

    /**
     * 获取DxmQueryRightOrderResponse
     * @param equityOrderInfo 权益信息
     * @return DxmQueryRightOrderResponse
     */
    public DxmQueryRightOrderResponse getDxmQueryRightOrderResponse(EquityOrderInfoVO equityOrderInfo) {
        DxmQueryRightOrderResponse dxmQueryRightOrderResponse = new DxmQueryRightOrderResponse();
        dxmQueryRightOrderResponse.setPrimeOrderList(Lists.newArrayList());
        if (equityOrderInfo != null) {
            DxmQueryRightOrderResponse.PrimeOrder primeOrder = new DxmQueryRightOrderResponse.PrimeOrder();
            primeOrder.setInstPrimeOrderId(equityOrderInfo.getChannelEquityOrderNo());
            primeOrder.setAmount(equityOrderInfo.getEquityInfo() != null ? Long.valueOf(equityOrderInfo.getEquityInfo().getAmount()) : 0L);
            primeOrder.setPaidAmount(equityOrderInfo.getPayInfo() != null  ? equityOrderInfo.getPayInfo().getAmount() : 0L);
            primeOrder.setRefundAmount(equityOrderInfo.getRefundInfo() != null ? equityOrderInfo.getRefundInfo().getAmount() : 0L);
            primeOrder.setStatus(convertEquityStatus(equityOrderInfo.getEquityStatus()));
            primeOrder.setValidStatus(convertValidStatus(equityOrderInfo.getEquityStatus()));
            primeOrder.setPayableStatus(0);
            primeOrder.setRefundableStatus(0);
            EquityInfoVO equityInfo = equityOrderInfo.getEquityInfo();
            if(equityInfo != null){
                primeOrder.setPrimePackageId(equityInfo.getProductCode());
                String productName = equityInfo.getProductName();
                String displayName = (productName != null && productName.length() > 6)
                        ? productName.substring(0,6)
                        : productName;
                primeOrder.setPrimePackageName(displayName);
                primeOrder.setPrice(Long.valueOf(equityInfo.getOriginalAmount()));
                primeOrder.setSalePrice(Long.valueOf(equityInfo.getAmount()));
                primeOrder.setOriginalPrice(Long.valueOf(equityInfo.getOriginalAmount()));
                //权益包提供主体截取前4个字，度小满限制4个字
                String equityProvider = StringUtils.isNotEmpty(equityInfo.getEquityProvider()) ? equityInfo.getEquityProvider() : "";
                primeOrder.setSupplier(equityProvider.length() > 4 ? equityProvider.substring(0, 4) : equityProvider);
                primeOrder.setSupplierPhone(equityInfo.getEquityProviderContact());
                List<String> equityDescList = Arrays.asList(
                        "三网话费、生活服务立省¥" + equityInfo.getSavingAmount() / 100,
                        "爱奇艺腾讯优酷影视会员免费领取",
                        equityInfo.getEquityNum() + "+项生活福利等待解锁",
                        "餐饮美食、出行娱乐专属优惠价"
                );
                primeOrder.setDescription(equityDescList);

            }

            primeOrder.setExpireTime(equityOrderInfo.getExpireDate() == null
                    ? "" : DateUtil.convert2Str(equityOrderInfo.getExpireDate(), DateUtil.STANDARD_DATE_TIME_FORMAT));

            buildRepayPlanList(equityOrderInfo, primeOrder);

            buildProductList(equityOrderInfo, primeOrder);

            dxmQueryRightOrderResponse.getPrimeOrderList().add(primeOrder);
        }

        return dxmQueryRightOrderResponse;
    }

    /**
     * 构建产品信息
     *
     * @param equityOrderInfo 权益订单信息
     * @param primeOrder 渠道权益订单信息
     */
    private void buildProductList(EquityOrderInfoVO equityOrderInfo, DxmQueryRightOrderResponse.PrimeOrder primeOrder) {
        //组装productList
        EquityInfoVO  equityInfoVO  = equityOrderInfo.getEquityInfo();
        EquitySubItemVO channelEquitySubItem = equityInfoVO != null ? equityInfoVO.getChannelEquitySubItem() : new EquitySubItemVO();
        //组装productList
        List<DxmQueryRightOrderResponse.ProductOrder> productList = Optional.of(channelEquitySubItem)
                .map(EquitySubItemVO::getEquityItems)
                .orElse(Collections.emptyList())
                .stream()
                .filter(Objects::nonNull)               // 过滤 null 元素
                .map(item -> {
                    DxmQueryRightOrderResponse.ProductOrder p = new DxmQueryRightOrderResponse.ProductOrder();
                    p.setPrimeProductId(item.getEquityItemCode());
                    String primeProductName = item.getEquityItemName();
                    String displayName = (primeProductName != null && primeProductName.length() >= 11)
                            ? primeProductName.substring(0, 8) + ".."
                            : primeProductName;
                    p.setPrimeProductName(displayName);
                    p.setPrice((item.getEquityItemPrice() == null
                            ? String.valueOf(0L) : item.getEquityItemPrice()/100) + "元");
                    p.setSalePrice(item.getEquityItemSalesPrice() == null
                            ? 0L : item.getEquityItemSalesPrice());
                    p.setOriginalPrice(item.getEquityItemPrice() == null
                            ? String.valueOf(0L) : item.getEquityItemPrice()/100  + "元");
                    p.setType(convertType(Integer.valueOf(item.getEquityItemType())));
                    String description = Optional.ofNullable(item.getEquityItemDescription())
                            .map(desc -> desc.length() > 14 ? desc.substring(0, 14) : desc)
                            .orElse("");
                    p.setDescription(description);
                    p.setLogoUrl(item.getEquityItemLogoUrl());
                    p.setUsedTimes(0);
                    p.setTotalTimes(1);
                    //p.setLastUseTime(CollectionUtil.size(usedEquityItems)>0
                           // ? DateUtil.convert2Str(usedEquityItems.get(0).getUsedTime(), DateUtil.STANDARD_DATE_TIME_FORMAT)
                           // : "");
                    p.setValidStatus(convertValidStatus(equityOrderInfo.getEquityStatus()));

                    p.setExpireTime(equityOrderInfo.getExpireDate() == null
                            ? "" : DateUtil.convert2Str(equityOrderInfo.getExpireDate(), DateUtil.STANDARD_DATE_TIME_FORMAT));
                    p.setExercise(getEquityUseUrl(equityOrderInfo.getChannelEquityOrderNo()));
                    return p;
                })
                .collect(Collectors.toList());
        primeOrder.setProductOrderList(productList);
    }

    /**
     * 构建产品信息
     *
     * @param equityOrderInfo 权益订单信息
     * @param primeOrder 渠道权益订单信息
     */
    private void buildRepayPlanList(EquityOrderInfoVO equityOrderInfo, DxmQueryRightOrderResponse.PrimeOrder primeOrder) {
        //组装repayPlanList
        List<DxmQueryRightOrderResponse.RepayPlan> repayPlanList = new ArrayList<>();
        DxmQueryRightOrderResponse.RepayPlan repayPlan = new DxmQueryRightOrderResponse.RepayPlan();
        repayPlan.setPeriod(1);
        repayPlan.setAmount(equityOrderInfo.getEquityInfo() != null ? Long.valueOf(equityOrderInfo.getEquityInfo().getAmount()) : 0L);
        repayPlan.setPaidAmount(equityOrderInfo.getPayInfo() != null  ? equityOrderInfo.getPayInfo().getAmount() : 0L);
        repayPlan.setStatus(convertStatus(equityOrderInfo.getEquityStatus()));
        EquityOrderPayVO payInfo = equityOrderInfo.getPayInfo();
        if(payInfo != null){
            repayPlan.setPayTime(payInfo.getPayAt()!= null ? DateUtil.convert2Str(payInfo.getPayAt(), DateUtil.STANDARD_DATE_TIME_FORMAT) :"");
            repayPlan.setPayDate(payInfo.getPayAt() != null ? DateUtil.convert2Str(payInfo.getPayAt(), DateUtil.STANDARD_DATE_FORMAT) : "");

        }else{
            repayPlan.setPayTime("");
            repayPlan.setPayDate("");
        }
        EquityOrderRefundVO refundInfo = equityOrderInfo.getRefundInfo();
        if(refundInfo != null){
            repayPlan.setRefundAmount(refundInfo.getAmount() != null ? refundInfo.getAmount() : 0L);
        }else {
            repayPlan.setRefundAmount(0L);
        }
        repayPlanList.add(repayPlan);

        primeOrder.setRepayPlanList(repayPlanList);
    }

    /**
     * 转换渠道订单状态
     * @param equityStatus 权益状态 权益状态 (INIT, OPEN, REFUNDING, REFUND, CLOSED, EXPIRED)
     * @return  订单状态：2-下单完成 3-下单失败 4-已取消
     */
    private Integer convertEquityStatus(String equityStatus) {
        switch (equityStatus) {
            case "INIT":
            case "OPEN":
            case "REFUNDING":
            case "REFUND":
            case "EXPIRED":
                return 2;
            case "CLOSED":
                return 4;
        }
        return 2;
    }


    /**
     * 转换渠道生效状态
     * @param equityStatus 权益状态 权益状态 (INIT, OPEN, REFUNDING, REFUND, CLOSED, EXPIRED)
     * @return  生效状态：1-待生效、2-生效中、3-已失效
     */
    private Integer convertValidStatus(String equityStatus) {
        switch (equityStatus) {
            case "INIT":
                return 1;
            case "OPEN":
                return 2;
            case "REFUNDING":
            case "CLOSED":
            case "REFUND":
            case "EXPIRED":
                return 3;
        }
        return 1;
    }
    /**
     * 转换渠道产品生效状态
     * @param equityStatus 权益状态 权益状态 (INIT, OPEN, REFUNDING, REFUND, CLOSED, EXPIRED)
     * @return  期序状态：1-待支付、2-支付中、3-已支付
     */
    private Integer convertStatus(String equityStatus) {

        switch (equityStatus) {
            case "INIT":
            case "CLOSED":
                return 1;
            case "OPEN":
            case "REFUNDING":
            case "REFUND":
            case "EXPIRED":
                return 3;
        }
        return 1;

    }

    /**
     * 权益类型转换
     * @param type
     * @return
     */
    private Integer convertType(Integer type) {
        switch (type) {
            case 1:
                return 1;
            case 2:
                return 2;
            case 3:
                return 3;
            case 4:
                return 4;
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
                return 5;
        }
        return 1;
    }

    private String getEquityUseUrl(String channelEquityOrderNo) {
        EquityUserUrlQueryRequest request = new EquityUserUrlQueryRequest();
        request.setChannelEquityOrderNo(channelEquityOrderNo);
        getEquityUseUrlHandlerService.verifyParameter(request);
        EquityUserUrlQueryResponse equityUserUrlQueryResponse = getEquityUseUrlHandlerService.handle( request);
        if (equityUserUrlQueryResponse != null && equityUserUrlQueryResponse.getEquityUserUrl() != null) {
            return equityUserUrlQueryResponse.getEquityUserUrl();
        }
        return "";
    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
