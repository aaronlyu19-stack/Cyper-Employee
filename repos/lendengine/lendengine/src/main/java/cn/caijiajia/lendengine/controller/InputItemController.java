package cn.caijiajia.lendengine.controller;

import cn.caijiajia.lendengine.controller.request.CountMonitorReq;
import cn.caijiajia.lendengine.controller.response.CountMonitorResp;
import cn.caijiajia.lendengine.service.statistics.IStatisticsService;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Auther: houjun
 * @Date: 2018/12/21 15:53
 * @Description:
 */
@RestController
@RequestMapping("/inputItem")
public class InputItemController {
    @Autowired
    private IStatisticsService statisticsService;

    private static List<Map<String, String>> getQueryResult(CountMonitorResp countMonitorResp) {
        if (countMonitorResp == null || CollectionUtils.isEmpty(countMonitorResp.getTableVoList())) {
            return Lists.newArrayList();
        }

        return countMonitorResp.getTableVoList().get(0).getFieldValues();
    }

    private static Integer getAssetBankValue(String assetBank, List<Map<String, String>> values) {
        if (CollectionUtils.isEmpty(values)) {
            return 0;
        }
        for (Map<String, String> mapList : values) {
            if (Objects.equals(assetBank, mapList.get("0"))) {
                return Integer.valueOf(LEUtils.nvl(mapList.get("1"), "0"));
            }
        }
        return 0;
    }

    /**
     * 获取资方的有效借款金额（confirmed,audited,auditing,lending,lent）
     * 返回资金方的对应的key值以及对应当日累积金额
     * key值格式为:[assetBank]todayValidTotalLendAmountFromLE
     * 如果对应的资方没有统计出来则给0
     * 多个资方以英文逗号隔开
     *
     * @param assetBanks
     * @return
     */
    @RequestMapping(value = "/validTotalLendAmount", method = RequestMethod.GET)
    public Map<String, Integer> getValidTotalLendAmount(String assetBanks) {
        if (StringUtils.isBlank(assetBanks)) {
            return Maps.newHashMap();
        }
        StringBuilder bankJoiners = new StringBuilder();
        List<String> assetBankList = TradeUtils.toList(assetBanks, ",");
        for (String assetBank : assetBankList) {
            if (!EnumUtils.getIfPresent(BankEnum.class, assetBank).isPresent()) {
                continue;
            }
            bankJoiners.append("'").append(assetBank).append("',");
        }
        bankJoiners.deleteCharAt(bankJoiners.length() - 1);

        CountMonitorReq countMonitorReq = new CountMonitorReq();
        List<CountMonitorReq.ReqVo> list = Lists.newArrayList();
        list.add(CountMonitorReq.ReqVo.builder()
                .title("")
                .showHeader(false)
                .columnName("")
                .rowName(null)
                .sql(Lists.newArrayList("select CONCAT(y.asset_bank,',', sum(y.lend_amount)) from t_lend_apply y  where  y.created_at>CURDATE() and asset_bank in (" + bankJoiners.toString() + ")\n" +
                        "and y.apply_status in ('confirmed','audited','auditing','lent','lending', 'payoff')"))
                .build());


        countMonitorReq.setReqVoList(list);
        CountMonitorResp countMonitorResp = statisticsService.businessMonitor(countMonitorReq);
        List<Map<String, String>> values = getQueryResult(countMonitorResp);

        Map<String, Integer> resultMap = Maps.newHashMap();
        for (String assetBank : assetBankList) {
            resultMap.put(assetBank + "todayValidTotalLendAmountFromLE", getAssetBankValue(assetBank, values));
        }
        return resultMap;
    }
}
