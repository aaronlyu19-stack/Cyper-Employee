package cn.caijiajia.fundcore.service.fundcore.lend.backtracking;

import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author liuchenglong
 * @date 2021/09/26 下午5:47
 */
@Component
@RequiredArgsConstructor
public class LendBackTrackingServiceFactory {

    private final List<LendBackTrackingService> lendBackTrackingServices;

    private final CommonLendBackTrackingServiceImpl commonLendBackTrackingService;

    public LendBackTrackingService getCreditAccountService(String bank) {
        return ServiceSupportUtils.getAnalysisService(lendBackTrackingServices, BankEnum.valueOf(bank), commonLendBackTrackingService);
    }
}
