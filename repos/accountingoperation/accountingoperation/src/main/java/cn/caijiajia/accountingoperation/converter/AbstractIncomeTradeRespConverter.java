package cn.caijiajia.accountingoperation.converter;

import cn.caijiajia.accountingoperation.common.resp.IncomeTradeResp;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Name: AbstractIncomeTradeRespConverter<br>
 * Date: 2018/5/11<br>
 * Time: 下午5:59<br>
 *
 * @author yaocheng
 */
public abstract class AbstractIncomeTradeRespConverter<T> {
    protected final Logger log = LoggerFactory.getLogger(getClass());


    public static final String REPAYMENT_TC_CODE = TradeTypeEnum.REPAYMENT.getTcCode();
    private static final Comparator<IncomeTradeResp> TRADE_RESP_COMPARATOR =
            Comparator.comparing(IncomeTradeResp::getTradeDate)
                    .thenComparing(IncomeTradeResp::getIncomeSerial)
                    .thenComparing(IncomeTradeResp::getStagePlanNo)
                    .reversed();

    /**
     * @see cn.caijiajia.loanutil.enums.TradeTypeEnum#REPAYMENT
     */
    public List<IncomeTradeResp> toIncomeTradeRespList(Collection<T> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        final Map<String, IncomeTradeResp> map = Maps.newHashMap();
        for (T it : list) {
            final String uniqueKey = getUniqueKeyFrom(it);
            final IncomeTradeResp mainTrade = map.computeIfAbsent(uniqueKey, s -> new IncomeTradeResp());
            if (REPAYMENT_TC_CODE.equals(getTcCodeFrom(it))) {
                processMain(it, mainTrade);
            } else {
                // if not main added to sublist
                final IncomeTradeResp subTrade = new IncomeTradeResp();
                processSub(it, subTrade);
                mainTrade.getSubIncomeTrades().add(subTrade);
            }
        }
        // sort the values
        return map.values().stream().filter(incomeTradeResp -> {
            if (StringUtils.isEmpty(incomeTradeResp.getTcCode())) {
                log.warn("不存在9002的分组被查到了,{}", incomeTradeResp.getSubIncomeTrades());
                // 过滤掉不对的内容
                return false;
            }
            return true;

        }).sorted(TRADE_RESP_COMPARATOR)
                .collect(Collectors.toList());
    }

    protected abstract void processSub(T it, IncomeTradeResp subTrade);

    protected void processMain(T it, IncomeTradeResp mainIncomeSerial) {
        processSub(it, mainIncomeSerial);
    }

    protected abstract String getTcCodeFrom(T it);

    protected abstract String getUniqueKeyFrom(T it);


    /*    public static String getDeductTypeEnumDescription(String value) {
        DeductTypeEnum anEnum = EnumUtils.getEnum(DeductTypeEnum.class, value);
        return anEnum == null ? "" : anEnum.getDescription();
    }*/
}
