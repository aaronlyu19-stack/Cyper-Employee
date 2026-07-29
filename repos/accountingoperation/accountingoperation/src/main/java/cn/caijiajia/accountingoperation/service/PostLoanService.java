package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoExtentBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.resp.PostLoanAmountQueryResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OfflineRepayOrderInfo;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrder;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PostLoanService {

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;

    @Resource(name = "${spring.application.name}")
    private RedisClient redisClient;

    @Autowired
    private Configs configs;

    public static final String AMOUNT_QUERY = "accountingoperation:post_loan_amount_query:";

    private static final String API_ASSET = "API_ASSET";
    private static final String HNB = "HNB";

    public PostLoanAmountQueryResp amountQuery(String uid) {
        PostLoanAmountQueryResp amountQueryResp = getPostLoanQueryCache(uid);
        if (amountQueryResp == null) {
            log.info("缓存失效从数据库查询:{}", uid);
            amountQueryResp = new PostLoanAmountQueryResp();
            List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryByUidAndStatus(uid, null);
            if (CollectionUtils.isNotEmpty(overFlowPayments)) {
                OverFlowPayment overFlowPayment = overFlowPayments.get(0);
                amountQueryResp.setTransDateTime(overFlowPayment.getTransDate());
                List<OverFlowPayment> availableOverFlowPayment = overFlowPayments.stream().filter(o -> Optional.ofNullable(o.getOverFlowAmount())
                        .orElse(0) > 0).collect(Collectors.toList());
                int sum = availableOverFlowPayment.stream().mapToInt(OverFlowPayment::getOverFlowAmount).sum();
                amountQueryResp.setTransTotalAmount(sum);
                CustomerInfoRes customerInfoRes = personasFeignClientProxy.findCustomer(uid, true);
                String customerNo = customerInfoRes.getCustomerNo();
                List<OfflineRepayWorkOrder> repayWorkOrders = offlineRepayWorkOrderService.selectWorkOrderByCustomer(customerNo, WorkOrderStatusEnum.PROCESS_SET);
                int totalAmount = 0;
                if (CollectionUtils.isNotEmpty(repayWorkOrders)) {
                    List<String> workOrderList = repayWorkOrders.stream().map(OfflineRepayWorkOrder::getWorkOrderNo).collect(Collectors.toList());
                    //查询订单分期信息
                    Map<String, String> apiAssetMap = new HashMap<>();
                    Map<String, String> notApiAssetMap = new HashMap<>();

                    List<OfflineRepayOrderInfo> offlineRepayOrderInfos = offlineRepayOrderInfoService.selectByWorkOrderNos(workOrderList);
                    for (OfflineRepayOrderInfo offlineRepayOrderInfo : offlineRepayOrderInfos) {
                        totalAmount += offlineRepayOrderInfo.getAmount();
                        if (StringUtils.isNotBlank(offlineRepayOrderInfo.getExtend())) {
                            OfflineRepayOrderInfoExtentBo extentBo = JSONObject.parseObject(offlineRepayOrderInfo.getExtend(), OfflineRepayOrderInfoExtentBo.class);
                            if (StringUtils.isNotBlank(extentBo.getBusinessType())) {
                                if (API_ASSET.equals(extentBo.getBusinessType())) {
                                    if (StringUtils.isBlank(apiAssetMap.get(offlineRepayOrderInfo.getOrderNo()))) {
                                        apiAssetMap.put(offlineRepayOrderInfo.getOrderNo(), extentBo.getChannel() == null ? "" : extentBo.getChannel());
                                    }
                                } else {
                                    notApiAssetMap.putIfAbsent(offlineRepayOrderInfo.getOrderNo(), extentBo.getBusinessType());
                                }
                            }
                        }
                    }
                    //反转分组
                    Map<String, List<String>> listMap = apiAssetMap.entrySet().stream().collect(Collectors.groupingBy(Map.Entry::getValue, Collectors.mapping(Map.Entry::getKey, Collectors.toList())));
                    Map<String, Integer> apiAssetAmountMap = listMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                            entry -> offlineRepayOrderInfos.stream().filter(o -> entry.getValue().contains(o.getOrderNo())).mapToInt(OfflineRepayOrderInfo::getAmount).sum()));

                    int otherAmount = offlineRepayOrderInfos.stream().filter(o -> notApiAssetMap.containsKey(o.getOrderNo())).mapToInt(OfflineRepayOrderInfo::getAmount).sum();
                    Map<String, Integer> otherAmountMap = new HashMap<>();
                    otherAmountMap.put(HNB, otherAmount);

                    amountQueryResp.setApiAssetAmountMap(apiAssetAmountMap);
                    amountQueryResp.setOtherAmountMap(otherAmountMap);
                    amountQueryResp.setInAccountAmount(totalAmount);
                }
                setPostLoanQueryCache(uid, amountQueryResp);
            }
        }
        return amountQueryResp;
    }

    public PostLoanAmountQueryResp getPostLoanQueryCache(String uid) {
        String value = redisClient.get(buildCacheKey(uid));
        log.info("{}从获取到的数据:{}", uid, value);
        if (StringUtils.isNotBlank(value)) {
            return JSONObject.parseObject(value, PostLoanAmountQueryResp.class);
        }
        return null;
    }


    public void setPostLoanQueryCache(String uid, PostLoanAmountQueryResp amountQueryResp) {
        try {
            int cacheTime = configs.getQueryAmountRedisCacheTime();
            String value = JSON.toJSONString(amountQueryResp);
            redisClient.getRedisOps().opsForValue().set(buildCacheKey(uid), value, cacheTime, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("保存贷后金额查询缓存异常！", e);
        }
    }


    public void deletePostLoanQueryCache(List<String> uidList) {
        try {
            if (CollectionUtils.isNotEmpty(uidList)) {
                List<String> keyList = uidList.stream().map(this::buildCacheKey).collect(Collectors.toList());
                redisClient.getRedisOps().delete(keyList);
            }
        } catch (Exception e) {
            log.warn("清除贷后金额查询缓存异常:{},{}", JSON.toJSONString(uidList), e);
        }
    }

    public String buildCacheKey(String uid) {
        return AMOUNT_QUERY + uid;
    }
}

