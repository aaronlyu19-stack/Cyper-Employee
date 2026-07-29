package cn.caijiajia.hbloandeal.service.translog;

import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.common.bo.ColorVO;
import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.BizTypeCode;
import cn.caijiajia.hbloandeal.common.enums.StageOrderStatus;
import cn.caijiajia.hbloandeal.config.ApiChannelCoreConfiguration;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.repay.ZaimiRepaymentService;
import cn.caijiajia.hbloandeal.util.ExceptionUtils;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.vo.TranslogVo;
import cn.caijiajia.lendengine.common.req.GetLendResultReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.form.resp.OrderInfo;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.TransStatusType;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.translog
 * @date:2020/12/10
 **/
@Service
public class TransLogShiftService {

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private ZaimiRepaymentService zaimiRepaymentService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private Configs configs;

    @Autowired
    private ApiChannelCoreConfiguration apiChannelCoreConfiguration;

    @Resource
    private CustomerSdkSupportService customerSdk;


    // 借款处理中状态
    public static List<String> lendingStatus = Arrays.asList(StageOrderStatus.CREATED.name(), StageOrderStatus.INVESTED.name(), StageOrderStatus.THIRD_PAYING.name());
    // 借款失败状态
    public static List<String> lendFailStatus = Arrays.asList(StageOrderStatus.LEND_FAIL.name(), StageOrderStatus.LOAN_DENIED.name());


    private static final String ORDER_DESC = "orderDesc";
    private static final String ORDER_URL = "orderUrl";
    private static final String DOCKING_RESULT = "dockingResult";
    private static final String DOCKING_EXT = "ext";

    /**
     * 获取资方ID
     *
     * @param orderNo
     * @return
     */
    public String getAssetIdByOrderNo(String orderNo) {
        StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(null, null, Lists.newArrayList(orderNo), null, false, false);
        if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
            if (BankEnum.BOC.name().equals(ordersInfo.getOrdersInfoList().get(0).getBank())
                    && StringUtils.isEmpty(ordersInfo.getOrdersInfoList().get(0).getAssetId())) {
                //兼容loanmarket订单
                return "BOC-WF";
            } else {
                return ordersInfo.getOrdersInfoList().get(0).getAssetId();
            }

        }
        return null;
    }

    public String getBizTypeTag(String orderNo) {
        String bizTypeTag = "";
        StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(null, null, Lists.newArrayList(orderNo), null, false, false);
        if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())
                && ProductEnum.ANY_REPAY.name().equals(ordersInfo.getOrdersInfoList().get(0).getProduct())) {
            bizTypeTag = BizTypeTag.REPAY_ANY;
        }
        return bizTypeTag;
    }

    public String getZaiMiOrderDesc(String orderNo) {
        JSONObject jsonObject = getLendExtInfo(orderNo);
        if (jsonObject != null && jsonObject.get(ORDER_DESC) != null) {
            return (String) jsonObject.get(ORDER_DESC);
        }
        return null;
    }

    public String getZaiMiOrderUrl(String orderNo) {
        JSONObject jsonObject = getLendExtInfo(orderNo);
        if (jsonObject != null && jsonObject.get(ORDER_URL) != null) {
            return (String) jsonObject.get(ORDER_URL);
        }
        return null;
    }

    public String getDockingResult(String orderNo) {
        JSONObject jsonObject = getLendExtInfo(orderNo);
        if (jsonObject != null && jsonObject.get(DOCKING_RESULT) != null) {
            return JSONObject.toJSONString(jsonObject.get(DOCKING_RESULT));
        } else {
            return getDockingResultFromBG(orderNo);
        }
    }

    private JSONObject getLendExtInfo(String orderNo) {
        Object fields = lendEngineFeignClient.lendExtendFields(orderNo);
        if (fields != null) {
            return JSON.parseObject(JSON.toJSONString(fields));
        }
        return null;
    }

    public Map<String, String> getBizTypeTagMap(List<String> orderNoList) {
        Map<String, String> bizTypeTagMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(orderNoList)) {
            StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(null, null, orderNoList, null, false, false);
            if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
                ordersInfo.getOrdersInfoList().stream()
                        .filter(orderInfo -> ProductEnum.ANY_REPAY.name().equals(orderInfo.getProduct()))
                        .forEach(orderInfo -> bizTypeTagMap.put(orderInfo.getOrderNo(), BizTypeTag.REPAY_ANY));
            }
        }
        return bizTypeTagMap;
    }

    /**
     * 借款数据
     *
     * @param pageIndex
     * @param pageSize
     * @return
     */
    public Map<String, Object> getMerchantPayFromLoan(int pageIndex, int pageSize) {
        List<String> bizTypeList = Lists.newArrayList(BizTypeCode.BALANCE_TRANSFER.name(), BizTypeCode.CASH.name(),
                BizTypeCode.TT_CASH.name(), BizTypeCode.TRAFFIC_TRANSFER.name(),
                BizTypeCode.HUGE_LOAN.name(), BizTypeCode.BUSINESS_LOAN.name(),
                BizTypeCode.HB_IMPREST.name(), BizTypeCode.HUGE_LOAN_OFFLINE.name(),
                BizTypeCode.CREDIT_TRANSACTION.name());
        StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(ParameterThreadLocal.getUid(), bizTypeList, null, null, false, false);
        //过滤拍拍贷订单
        List<String> filterChannelList = apiChannelCoreConfiguration.filterChannelList();
        if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
            List<OrdersInfo> ordersInfoList = ordersInfo.getOrdersInfoList().stream().filter(x -> !filterChannelList.contains(x.getChannel())).collect(Collectors.toList());
            ordersInfo.setOrdersInfoList(ordersInfoList);
        }
        boolean isEnd = true;
        List<OrdersInfo> orderInfoList = Lists.newArrayList();
        if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
            isEnd = ordersInfo.getOrdersInfoList().size() < pageSize || pageSize * pageIndex >= ordersInfo.getOrdersInfoList().size();
            orderInfoList = LoandealUtils.page(ordersInfo.getOrdersInfoList().stream().sorted(Comparator.comparing(OrdersInfo::getCreatedAt).reversed()).collect(Collectors.toList()),
                    pageIndex, pageSize);
        }

        Map<String, Object> resultMap = Maps.newHashMap();
        resultMap.put("hasNext", !isEnd);
        resultMap.put("transLog", buildTransLogVos(orderInfoList));
        return resultMap;
    }

    /**
     * 借款记录信息组装
     *
     * @param orderInfoList
     * @return
     */
    public List<TranslogVo> buildTransLogVos(List<OrdersInfo> orderInfoList) {
        List<TranslogVo> transLogVos = Lists.newArrayList();
        if (CollectionUtils.isEmpty(orderInfoList)) {
            return transLogVos;
        }
        Map<String, String> bizTypeTagMap = orderInfoList.stream()
                .filter(orderInfo -> ProductEnum.ANY_REPAY.name().equals(orderInfo.getProduct()))
                .collect(Collectors.toMap(OrdersInfo::getOrderNo, OrdersInfo::getProduct, (key1, key2) -> key1));
        orderInfoList.forEach(orderInfo -> {
            try {
                String channelDesc;
                ColorVO deductType = null;
                channelDesc = lpFunctions.getLendChannelDesc(null);
                if (BizTypeTag.hasRepayAnyTag(bizTypeTagMap.get(orderInfo.getOrderNo()))) {
                    deductType = ColorVO.builder()
                            .value("随借随还")
                            .color("#5fcdd3")
                            .build();
                }

                boolean zaimiNewFlag = false;
                if (BusinessTypeEnum.CREDIT_TRANSACTION.name().equals(orderInfo.getBusinessType())) {
                    zaimiNewFlag = zaimiRepaymentService.zaimiNewFlag(orderInfo.getOrderNo());
                }
                CardWrapper cardWrapper = null;
                if (StringUtils.isNotEmpty(orderInfo.getLendCardId())) {
                    // 客户中心sdk迁移
                    cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), orderInfo.getLendCardId());
                }
                TranslogVo translogVo = TranslogVo.builder()
                        .bankName(getBankName(cardWrapper))
                        .shortCardNo(getShortCardNo(cardWrapper))
                        .orderNo(orderInfo.getOrderNo())
                        .principle(MoneyUtil.decimalFormatFromFen(orderInfo.getPrincipal()))
                        .businessType(orderInfo.getBusinessType())
                        .tradeStatus(getTransStatus(orderInfo.getLendStatus()))
                        .tradeStatusDesp(getTransStatusDesp(getTransStatus(orderInfo.getLendStatus())))
                        .transDate(orderInfo.getCreatedAt() == null ? "" :
                                new SimpleDateFormat("yyyy.MM.dd (E) HH:mm:ss", Locale.CHINA).format(orderInfo.getCreatedAt()).replace("星期", "周"))
                        .transCreateDate(orderInfo.getCreatedAt())
                        .orderDesp(buildOrderDes(orderInfo, cardWrapper))
                        .deductType(deductType)
                        .orderId(orderInfo.getCusOrderNo())
                        .businessDesc(businessDesc(orderInfo.getBusinessType(), orderInfo.getBank()))
                        .channel(StringUtils.isEmpty(channelDesc) ? null : "<font color='#94685c'>借款渠道:" + channelDesc + "</font>")
                        .combineOrderFlag(false)
                        .zaimiNewFlag(zaimiNewFlag)
                        .transApplyId(orderInfo.getOrderNo())
                        .build();
                transLogVos.add(translogVo);
            } catch (Exception e) {
                throw ExceptionUtils.getNormalizeException(e);
            }
        });
        return transLogVos;
    }

    /**
     * 获取借款卡银行名称
     *
     * @param cardWrapper
     * @return
     */
    private String getBankName(CardWrapper cardWrapper) {
        if (cardWrapper != null && cardWrapper.getCard() != null) {
            return cardWrapper.getCard().getBankName();
        }
        return null;
    }

    /**
     * 获取借款卡卡号
     *
     * @param cardWrapper
     * @return
     */
    private String getShortCardNo(CardWrapper cardWrapper) {
        if (cardWrapper != null && cardWrapper.getCard() != null && StringUtils.isNotEmpty(cardWrapper.getCard().getCardNo())) {
            return "(" + cardWrapper.getCard().getCardNo().substring(cardWrapper.getCard().getCardNo().length() - 4) + ")";
        }
        return null;
    }

    /**
     * 获取业务类型描述
     *
     * @param businessType
     * @param bank
     * @return
     */
    public String businessDesc(String businessType, String bank) {
        String businessDesc = null;
        Map<String, JSONObject> transLogBusinessDescConfig = configs.getTransLogBusinessDescConfig();
        JSONObject config = transLogBusinessDescConfig.get(businessType);
        if (config != null) {
            if (cn.caijiajia.hbloandeal.bo.BizTypeCode.CREDIT_TRANSACTION.name().equals(businessType) && AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs)) {
                return config.getString("enjoyPay");
            }
            if (config.containsKey(bank)) {
                return config.getString(bank);
            } else {
                businessDesc = config.getString("default");
            }
        }

        return businessDesc;
    }

    /**
     * 获取交易状态
     *
     * @param lendStatus
     * @return
     */
    public String getTransStatus(String lendStatus) {
        if (StageOrderStatus.LENDING.name().equals(lendStatus)
                || StageOrderStatus.EXCEED.name().equals(lendStatus)
                || StageOrderStatus.SOLD.name().equals(lendStatus)
                || StageOrderStatus.WRITE_OFF.name().equals(lendStatus)
                || StageOrderStatus.WRITING_OFF.name().equals(lendStatus)) {
            return TransStatusEnum.LEND_SUCCESS.name();
        }

        if (StageOrderStatus.PAY_OFF.name().equals(lendStatus)) {
            return TransStatusEnum.PAY_SUCCESS.name();
        }

        if (StageOrderStatus.LEND_FAIL.name().equals(lendStatus)
                || StageOrderStatus.LOAN_DENIED.name().equals(lendStatus)
                || StageOrderStatus.CANCELLED.name().equals(lendStatus)) {
            return TransStatusEnum.LEND_FAILED.name();
        }

        return TransStatusEnum.LEND_UNKNOWN.name();
    }


    /**
     * @param lendStatus 借款订单状态 还享花订单状态转换
     * @see cn.caijiajia.loan.common.constants.StageOrderStatus
     */
    public String obtainTradeStatusDesc(String lendStatus) {
        if (lendFailStatus.contains(lendStatus)) {
            return "借款失败";
        } else if (lendingStatus.contains(lendStatus)) {
            return "借款处理中";
        } else if (StageOrderStatus.LENDING.name().equals(lendStatus)) {
            return "还款中";
        } else if (StageOrderStatus.EXCEED.name().equals(lendStatus)) {
            return "已逾期";
        } else if (StageOrderStatus.PAY_OFF.name().equals(lendStatus)) {
            return "已结清";
        } else if (StageOrderStatus.WRITING_OFF.name().equals(lendStatus) || StageOrderStatus.WRITE_OFF.name().equals(lendStatus) || StageOrderStatus.SOLD.name().equals(lendStatus)) {
            return "还款中";
        } else {
            return "";
        }
    }

    public String getTransStatusDesp(String lendStatus) {
        // 还款流程优化6.0
        Map<String, String> repayLendDetailDescConfig = configs.getRepayLendDetailDescConfig();
        if (MapUtil.isNotEmpty(repayLendDetailDescConfig) && StringUtils.isNotBlank(repayLendDetailDescConfig.get(lendStatus))) {
            return repayLendDetailDescConfig.get(lendStatus);
        }
        return TransStatusType.fromName(TransStatusEnum.LEND_UNKNOWN.name()).getTitle();
    }

    /**
     * 获取订单描述信息
     *
     * @param ordersInfo
     * @param cardWrapper
     * @return
     */
    private String buildOrderDes(OrdersInfo ordersInfo, CardWrapper cardWrapper) {
        String zaimiOrderDesc = "";
        if (BizTypeCode.CREDIT_TRANSACTION.name().equals(ordersInfo.getBusinessType())) {
            zaimiOrderDesc = getZaiMiOrderDesc(ordersInfo.getOrderNo());
        }
        if (StringUtils.isNotBlank(zaimiOrderDesc)) {
            return zaimiOrderDesc;
        }

        StringBuilder sb = new StringBuilder();
        if (cn.caijiajia.loanutil.enums.BusinessTypeEnum.CREDIT_TRANSACTION.toString().equals(ordersInfo.getBusinessType())) {
            sb.append(getCtOrderDesp(ordersInfo.getUid(), ordersInfo.getOrderNo()));
        } else {
            sb.append("借款至 ").append(getBankName(cardWrapper)).append(getShortCardNo(cardWrapper));
        }
        return sb.toString();
    }

    /**
     * 获取白条订单信息
     *
     * @param uid
     * @param orderNo
     * @return
     */
    public String getCtOrderDesp(String uid, String orderNo) {
        Map<String, Object> orders = loanFeignClient.getStageOrders(
                uid,
                orderNo,
                Lists.newArrayList(BusinessTypeEnum.CREDIT_TRANSACTION.toString()),
                null,
                false,
                null,
                null,
                null,
                null
        );
        StringBuilder sb = new StringBuilder();
        List<OrderInfo> ordersInfoList = JSON.parseArray(JSONObject.toJSONString(orders.get("orderInfoList")), OrderInfo.class);
        if (!CollectionUtils.isEmpty(ordersInfoList)) {
            OrderInfo order = ordersInfoList.get(0);
            OrderInfo.DepositInfo depositInfo = order.getDepositInfo();
            String merchant = depositInfo == null ? null : depositInfo.getProduct();
            if (StringUtils.isNotEmpty(merchant)) {
                sb.append(merchant);
            } else {
                sb.append("商品信息");
            }
        } else {
            sb.append("商品信息");
        }
        return sb.toString();
    }

    /**
     * 通过docking获取出资比例信息
     *
     * @param orderNo
     * @return
     */
    private String getDockingResultFromBG(String orderNo) {
        GetLendResultResp lendResult = lendEngineFeignClient.getLendResult(GetLendResultReq.builder().orderNo(orderNo).build());
        if (lendResult != null) {
            QueryTradeReq queryTradeReq = new QueryTradeReq();
            queryTradeReq.setBizSerial(lendResult.getBizSerial());
            queryTradeReq.setStageOrderNo(lendResult.getOrderNo());
            queryTradeReq.setBank(lendResult.getAssetBank());
            Map<String, Object> queryResult = bankGatewayProxyService.queryTradeStatus(queryTradeReq);
            if (queryResult.get(DOCKING_EXT) != null) {
                return JSONObject.toJSONString(queryResult.get(DOCKING_EXT));
            }
        }
        return null;
    }
}
