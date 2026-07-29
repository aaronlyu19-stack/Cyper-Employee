package cn.caijiajia.fundcore.service.fundcore.repair;

import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class RepairOrderService {
    @Autowired
    private RepayConfigs repayConfigs;

    /**
     * 该方法用于核心补订单后，映射获取原始订单号
     * @param orderNo
     */
    public String getOriginOrderNo(String orderNo) {
        return Optional.ofNullable(repayConfigs.getLoanOrderMapping()).map(orderMapping -> orderMapping.get(DbKeyThreadlocalStore.getBankThreadLocal()))
                .map(orderNoMap -> orderNoMap.keySet().contains(orderNo) ? orderNoMap.get(orderNo) : orderNo).orElse(orderNo);
    }

    /**
     * 该方法用于核心补订单后，映射获取新的订单号
     * @param originOrderNo
     * @return
     */
    public String getLoanOrderNo(String originOrderNo) {
        return Optional.ofNullable(repayConfigs.getLoanOrderMapping()).map(orderMapping -> orderMapping.get(DbKeyThreadlocalStore.getBankThreadLocal()))
                .map(orderNoMap -> {
                    Set<Map.Entry<String, String>> entries = orderNoMap.entrySet();
                    for (Map.Entry<String, String> entry : entries) {
                        if (entry.getValue().contains(originOrderNo)) {
                            return entry.getKey();
                        }
                    }
                    return originOrderNo;
                }).orElse(originOrderNo);
    }
}
