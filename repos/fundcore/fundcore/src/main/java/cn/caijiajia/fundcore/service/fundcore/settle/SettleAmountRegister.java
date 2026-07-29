package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.fundcore.util.FundCoreUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.core.OrderComparator;

import java.util.List;
import java.util.Map;


public class SettleAmountRegister {
    private List<SettleAmountService> settleAmountServiceList;
    private Map<String, SettleAmountService> stringSettleAmountServiceMap;

    public SettleAmountService service(String bank) {
        return stringSettleAmountServiceMap.get(bank);
    }

    public SettleAmountRegister() {
        settleAmountServiceList = createList();
        stringSettleAmountServiceMap = createMap();
    }


    public boolean register(SettleAmountService settleAmountService) {
        if (settleAmountServiceList.contains(settleAmountService) || settleAmountService == this) {
            return false;
        }
        settleAmountServiceList.add(settleAmountService);
        List<String> settleAmountService1 = FundCoreUtils.getBank(settleAmountService, "SettleAmountService");
        settleAmountService1.forEach(service -> {
            SettleAmountService settleAmountService2 = stringSettleAmountServiceMap.get(service);
            if (settleAmountService2 != null) {
                List<SettleAmountService> settleAmountServices = Lists.newArrayList(settleAmountService, settleAmountService2);
                OrderComparator.sort(settleAmountServices);
                settleAmountService2 = settleAmountServices.get(0);
            } else {
                settleAmountService2 = settleAmountService;
            }
            stringSettleAmountServiceMap.put(service, settleAmountService2);
        });
        return true;
    }

    protected Map<String, SettleAmountService> createMap() {
        return Maps.newHashMap();
    }

    protected List<SettleAmountService> createList() {
        return Lists.newArrayList();
    }


}
