package cn.caijiajia.repayengine.service.test.utils;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.service.test.creator.OrdersInfoCreator;
import cn.caijiajia.repayengine.service.test.data.TestDataStore;
import cn.caijiajia.repayengine.service.test.entity.TestUserInfo;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
public class DataStoreUtil {

    private static final LinkedHashMap<String, OrdersInfo> ORDER_INFO_MAP = Maps.newLinkedHashMap();
    private static final HashMultimap<TestUserInfo, OrdersInfo> USER_ORDER_GROUP = HashMultimap.create();

    static {
        TestDataStore.orderInfoList.stream()
                .map(OrdersInfoCreator::createStageOrder)
                .collect(Collectors.toList()).forEach(ordersInfo -> {
            ORDER_INFO_MAP.put(ordersInfo.getOrderNo(), ordersInfo);
        });

        ORDER_INFO_MAP.values().stream().collect(Collectors.groupingBy(OrdersInfo::getUid)).forEach((uid, orderList) -> {
            for (TestUserInfo userTestInfo : TestDataStore.userInfoList) {
                if (StringUtils.equals(userTestInfo.getUid(), uid)) {
                    USER_ORDER_GROUP.putAll(userTestInfo, orderList);
                }
            }
        });
    }

    public static List<OrdersInfo> getOrdersInfoByUserInfoList(TestUserInfo userInfo) {
        return getOrdersInfoSetByUserInfo(userInfo).stream().collect(Collectors.toList());
    }

    public static OrdersInfo getOrdersInfoByUserInfo(TestUserInfo userInfo) {
        return getOrdersInfoSetByUserInfo(userInfo).iterator().next();
    }

    private static Set<OrdersInfo> getOrdersInfoSetByUserInfo(TestUserInfo userInfo) {
        return USER_ORDER_GROUP.get(userInfo);
    }


    public static OrdersInfo getOrdersInfoByStageOrderNo(String stageOrderNo) {
        return Objects.requireNonNull(ORDER_INFO_MAP.get(stageOrderNo), stageOrderNo);
    }

    public static List<OrdersInfo> getOrdersInfoListByStageOrderNos(List<String> stageOrderNoList) {
        return stageOrderNoList.stream().distinct()
                .map(stageOrderNo -> Objects.requireNonNull(ORDER_INFO_MAP.get(stageOrderNo), stageOrderNo))
                .collect(Collectors.toList());
    }

    public static List<OrdersInfo> getOrdersInfoByUid(String uid) {
        return ORDER_INFO_MAP.values().stream()
                .filter(order -> StringUtils.equals(order.getUid(), uid))
                .collect(Collectors.toList());
    }

    public static Pair<OrdersInfo, OrdersInfo.PlanInfo> getPlanInfoPairByStagePlanNo(String stagePlanNo) {
        for (OrdersInfo order : ORDER_INFO_MAP.values()) {
            for (OrdersInfo.PlanInfo planInfo : order.getPlanInfoList()) {
                if (StringUtils.equals(planInfo.getStagePlanNo(), stagePlanNo)) {
                    return Pair.of(order, planInfo);
                }
            }
        }
        throw new CjjServerException();
    }
}
