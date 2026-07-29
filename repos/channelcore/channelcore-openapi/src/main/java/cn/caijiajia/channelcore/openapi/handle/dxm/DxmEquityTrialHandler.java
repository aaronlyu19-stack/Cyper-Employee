package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.difference.defaults.handle.equity.EquityInfoQueryHandlerService;
import cn.caijiajia.channelcore.entity.entity.EquitySubItemVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmEquityInfoQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmEquityTrialResponse;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lianting
 * @date 2025/0715 16:50
 */
@RestFulHandler(name = "dxmEquityTrial", describe = "【接口】度小满权益借款试算")
public class DxmEquityTrialHandler extends AbsRestFulHandlerService<DxmEquityInfoQueryRequest, DxmEquityTrialResponse> {
    @Autowired
    private EquityInfoQueryHandlerService equityInfoQueryHandlerService;

    @Override
    public void verifyParameter(DxmEquityInfoQueryRequest request) throws BizException {
        equityInfoQueryHandlerService.verifyParameter(request);
    }

    @Override
    public DxmEquityTrialResponse handle(DxmEquityInfoQueryRequest request) throws ServiceException {
        EquityInfoQueryResponse equityInfoQueryResponse = equityInfoQueryHandlerService.handle(request);

        List<DxmEquityTrialResponse.PrimeTrialResult> primeTrialResult = Lists.newArrayList();
        DxmEquityTrialResponse.PrimeTrialResult primeTrial = new DxmEquityTrialResponse.PrimeTrialResult();
        primeTrial.setPrimePackageId(equityInfoQueryResponse.getProductCode());
        String productName = equityInfoQueryResponse.getProductName();
        String displayName = (productName != null && productName.length() >= 6)
                ? productName.substring(0, 6)
                : productName;
        primeTrial.setPrimePackageName(displayName);
        primeTrial.setRepaymentMethod(22);
        primeTrial.setPeriods(request.getPeriods());

        primeTrial.setSalePrice(Long.valueOf(equityInfoQueryResponse.getAmount()));
        primeTrial.setOriginalPrice(Long.valueOf(equityInfoQueryResponse.getOriginalAmount()));
        primeTrial.setPrice(Long.valueOf(equityInfoQueryResponse.getOriginalAmount()));
        //权益包提供主体截取前4个字，度小满限制4个字
        String equityProvider = StringUtils.isNotEmpty(equityInfoQueryResponse.getEquityProvider()) ? equityInfoQueryResponse.getEquityProvider() : "";
        primeTrial.setSupplier(equityProvider.length() > 4 ? equityProvider.substring(0, 4) : equityProvider);
        primeTrial.setSupplierPhone(equityInfoQueryResponse.getEquityProviderContact());
        List<String> equityDescList = Arrays.asList(
                "三网话费、生活服务立省¥" + equityInfoQueryResponse.getSavingAmount() / 100,
                "爱奇艺腾讯优酷影视会员免费领取",
                equityInfoQueryResponse.getEquityNum() + "+项生活福利等待解锁",
                "餐饮美食、出行娱乐专属优惠价"
        );
        primeTrial.setDescription(equityDescList);

        buildProtocolList(equityInfoQueryResponse, primeTrial);

        primeTrial.setSaleType(1);
        primeTrial.setPayType(1);

        buildRepayPlanList(equityInfoQueryResponse, primeTrial);
        buildProductList(equityInfoQueryResponse, primeTrial);

        primeTrialResult.add(primeTrial);
        DxmEquityTrialResponse dxmEquityTrialResponse = new DxmEquityTrialResponse();
        dxmEquityTrialResponse.setPrimeTrialResultList(primeTrialResult);
        return dxmEquityTrialResponse;
    }

    /**
     * 构建组装productList
     * @param equityInfoQueryResponse 权益试算响应
     * @param primeTrial 试算结果
     */
    private void buildProductList(EquityInfoQueryResponse equityInfoQueryResponse, DxmEquityTrialResponse.PrimeTrialResult primeTrial) {
        EquitySubItemVO channelEquitySubItem = equityInfoQueryResponse.getChannelEquitySubItem();
        //组装productList
        List<DxmEquityTrialResponse.ProductInfo> productList = Optional.of(channelEquitySubItem)
                .map(EquitySubItemVO::getEquityItems)
                .orElse(Collections.emptyList())
                .stream()
                .filter(Objects::nonNull)               // 过滤 null 元素
                .map(item -> {
                    DxmEquityTrialResponse.ProductInfo p = new DxmEquityTrialResponse.ProductInfo();
                    p.setPrimeProductId(item.getEquityItemCode());
                    String primeProductName = item.getEquityItemName();
                    String displayName = (primeProductName != null && primeProductName.length() >= 11)
                            ? primeProductName.substring(0, 8) + ".."
                            : primeProductName;
                    p.setPrimeProductName(displayName);
                    p.setPrice(item.getEquityItemPrice() == null
                            ? 0L : item.getEquityItemPrice());
                    p.setSalePrice(item.getEquityItemSalesPrice() == null
                            ? 0L : item.getEquityItemSalesPrice());
                    p.setOriginalPrice(item.getEquityItemPrice() == null
                            ? 0L : item.getEquityItemPrice());
                    p.setType(convertType(Integer.valueOf(item.getEquityItemType())));
                    String description = Optional.ofNullable(item.getEquityItemDescription())
                            .map(desc -> desc.length() > 14 ? desc.substring(0, 14) : desc)
                            .orElse("");
                    p.setDescription(description);
                    p.setLogoUrl(item.getEquityItemLogoUrl());
                    return p;
                })
                .collect(Collectors.toList());
        primeTrial.setProductList(productList);
    }

    /**
     * 组装repayPlanList
     *
     * @param equityInfoQueryResponse 权益试算响应
     * @param primeTrial 试算结果
     */
    private void buildRepayPlanList(EquityInfoQueryResponse equityInfoQueryResponse, DxmEquityTrialResponse.PrimeTrialResult primeTrial) {
        //组装repayPlanList
        List<DxmEquityTrialResponse.RepayPlan> repayPlanList = new ArrayList<>();
        DxmEquityTrialResponse.RepayPlan repayPlan = new DxmEquityTrialResponse.RepayPlan();
        repayPlan.setPeriod(1);
        repayPlan.setAmount(Long.valueOf(equityInfoQueryResponse.getAmount()));
        repayPlan.setPayDate(DateUtil.convert2Str(new Date(), DateUtil.STANDARD_DATE_FORMAT));

        repayPlanList.add(repayPlan);
        primeTrial.setRepayPlanList(repayPlanList);
    }

    /**
     * 组装协议列表
     *
     * @param equityInfoQueryResponse 权益试算响应
     * @param primeTrial 试算结果
     */
    private void buildProtocolList(EquityInfoQueryResponse equityInfoQueryResponse, DxmEquityTrialResponse.PrimeTrialResult primeTrial) {
        //组装protocolList
        List<DxmEquityTrialResponse.PrimeTrialResult.Protocol> protocolList = Optional.of(equityInfoQueryResponse)
                .map(EquityInfoQueryResponse::getContractList)
                .orElse(Collections.emptyList())
                .stream()
                .map(contract -> {
                    DxmEquityTrialResponse.PrimeTrialResult.Protocol protocol = new DxmEquityTrialResponse.PrimeTrialResult.Protocol();
                    protocol.setProtocolName(contract.getTitle());
                    protocol.setProtocolUrl(contract.getUrl());
                    return protocol;
                })
                .collect(Collectors.toList());
        primeTrial.setProtocolList(protocolList);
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


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
