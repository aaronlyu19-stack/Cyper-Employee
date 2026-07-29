package cn.caijiajia.fundcore.service.fundcore.credit.sync.filter;

import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 组合式渠道过滤
 *
 * @Author wangjingyuan
 * @Date 2020/11/26 10:50 上午
 * @Version 1.0
 **/
@Slf4j
@Service
@Primary
public class CompositeChannelFilter implements IChannelFilter {

    @Autowired(required = false)
    private List<IChannelFilter> channelFilters;

    /**
     * ALLINPAY: 通联
     * BAOFOOPAY： 宝付
     */
    private static List<String> DEFAULT_CHANNEL = Lists.newArrayList("ALLINPAY", "BAOFOOPAY");

    /** 资金方专属渠道列表，未配置的走 DEFAULT_CHANNEL */
    private static final Map<String, List<String>> BANK_CHANNEL_MAP = new HashMap<>();
    static {
        BANK_CHANNEL_MAP.put("QINNOBANK", Lists.newArrayList("BAOFOOPAY"));
    }

    /**
     * 筛选待同步的签约渠道信息
     *
     * @param bank
     * @param creditContractInfos
     * @return
     */
    @Override
    public List<CreditContractInfo> getFilteredChannel(String bank, Map<String, CreditContractInfo> creditContractInfos) {
        if (CollectionUtils.isNotEmpty(channelFilters)) {
            IChannelFilter channelFilter = ServiceSupportUtils.getAnalysisService(channelFilters, BankEnum.valueOf(bank));
            if (channelFilter != null) {
                return channelFilter.getFilteredChannel(bank, creditContractInfos);
            }
        }
        if (creditContractInfos != null && creditContractInfos.size() > 0) {
            List<String> channels = BANK_CHANNEL_MAP.getOrDefault(bank, DEFAULT_CHANNEL);
            return creditContractInfos.entrySet().stream()
                    .filter(entry -> channels.contains(entry.getKey()))
                    .findFirst()
                    .map(entry -> Lists.newArrayList(entry.getValue()))
                    .orElse(null);
        }
        return null;
    }
}

