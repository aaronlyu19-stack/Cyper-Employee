package cn.caijiajia.fundcore.service.fundcore.credit.access;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.CreditAccessEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.access.filter.ICreditAccessFilter;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 授信申请过滤链
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 18:34
 * @Version 1.0
 **/
@Slf4j
@Service
public class CreditAccessChain {

    @Autowired
    private List<ICreditAccessFilter> filters;

    /**
     * 判断是否可授信申请
     *
     * @param creditInfo 授信申请信息
     * @return 未通过许可的信息
     */
    Tuple<CreditAccessEnum, String> isCreditAccess(CreditInfo creditInfo, LendTransBo lendTransBo) {
        BankEnum curBank = BankEnum.valueOf(creditInfo.getChannel());
        return filters.stream()
                // 选择所有支持当前资方的过滤器
                .filter(filter -> {
                    Class<?> clazz = filter.getClass();
                    if (clazz.isAnnotationPresent(SupportBank.class)) {
                        SupportBank annonation = clazz.getAnnotation(SupportBank.class);
                        return annonation.value() == curBank ||
                                Lists.newArrayList(annonation.supportBanks()).contains(curBank);
                    } else {
                        return false;
                    }
                })
                .peek(filter -> log.info("资方{}配置授信过滤器{}", curBank, filter.getClass()))
                // 所有支持当前资方的过滤器都满足则可继续授信
                .map(filter -> filter.isCreditAccess(creditInfo, lendTransBo))
                // 所有未通过的许可
                .filter(filterResult -> filterResult.getLeft() != CreditAccessEnum.ACCESS)
                // 打印日志
                .peek(filter -> log.info("资方{}未通过授信过滤器，原因：{}", curBank, JSON.toJSONString(filter)))
                .findAny().orElse(null);
    }

}
