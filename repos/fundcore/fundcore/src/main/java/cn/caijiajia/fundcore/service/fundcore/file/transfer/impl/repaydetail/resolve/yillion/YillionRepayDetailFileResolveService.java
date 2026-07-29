package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.yillion;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.common.AbstractYillionRepaySearchService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_1;
import static java.util.stream.Collectors.toList;

/**
 * 亿联银行还款解析文件
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 1:39 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.YILLION)
public class YillionRepayDetailFileResolveService extends AbstractYillionRepaySearchService
        implements IRepayDetailResolveService {


    /**
     * 实际查询的为translog记录，返回的StagePlan为构造的包含trans_serialY
     *
     * @param execDt
     * @return
     */
    @Override
    public List<String> getStagePlans(Date execDt) {
        List<StagePlan> totalStagePlans = Lists.newArrayList();
        List<StagePlan> normalRepayPlans = getNormalRepayPlan(execDt);
        totalStagePlans.addAll(normalRepayPlans);
        List<StagePlan> advanceRepayPlans = getAdvanceRepayPlan(execDt);
        totalStagePlans.addAll(advanceRepayPlans);
        return totalStagePlans.stream()
                // 订单号|期号#最大还款期号
                .map(stagePlan -> stagePlan.getStageOrderNo() + SPLIT_SYMBOL_1 + stagePlan.getStageNo())
                .collect(toList())
                ;
    }
}
