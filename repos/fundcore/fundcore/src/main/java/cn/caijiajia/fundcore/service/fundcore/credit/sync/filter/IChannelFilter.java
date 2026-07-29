package cn.caijiajia.fundcore.service.fundcore.credit.sync.filter;

import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;

import java.util.List;
import java.util.Map;

/**
 * 渠道过滤器
 *
 * @Author wangjingyuan
 * @Date 2020/11/25 6:24 下午
 * @Version 1.0
 **/
public interface IChannelFilter {

    /**
     * 获取过滤后的渠道
     *
     * @return
     */
    List<CreditContractInfo> getFilteredChannel(String bank, Map<String, CreditContractInfo> creditContractInfos);

}
