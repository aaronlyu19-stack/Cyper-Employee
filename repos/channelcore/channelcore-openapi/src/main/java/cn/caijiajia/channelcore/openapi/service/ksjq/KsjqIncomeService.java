package cn.caijiajia.channelcore.openapi.service.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.KsqbIncomeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 收益
 *
 * @author wuxiaoxing
 * @date 2024/5/15 14:32
 */
@Slf4j
@Service
public class KsjqIncomeService extends KsqbIncomeService {

    public static String getIncomeNotify() {
        return "/loan/gateway/provider/LOAN_HUANBEIP/cash/credit/income/notify";
    }

    public static String getIncomeDetailNotify() {
        return "/loan/gateway/provider/LOAN_HUANBEIP/cash/credit/income/detail/notify";
    }

}
