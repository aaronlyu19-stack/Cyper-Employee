package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.totalaccount;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import com.google.common.collect.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 总账文件，为了便于嵌入现有流程，直接在此处生成完整的数据返回
 */
@Service
public class DefaultTotalAccountFileGenAndTransferService implements ITotalAccountResolveService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<String> getTotalAccountItem(String bank, Date execDt) {
        List<String> resp = new ArrayList<>();
        resp.add(getTotalLendedAmount(bank, execDt));
        resp.addAll(getTotalRepayAmount(bank, execDt));
        return resp;
    }

    /**
     *
     * 获取date内放款总额，以资方成功为准
     *
     * @param bank
     * @param date
     * @return
     */
    private String getTotalLendedAmount(String bank, Date date) {
        List<StageOrder> orders = stageOrderService.getOrdersByFundStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), new DateTime(date).withTimeAtStartOfDay().toDate());
        if (!CollectionUtils.isEmpty(orders)) {
            Integer sum = orders.stream().map(StageOrder::getAmount).reduce(Integer::sum).orElse(0);
            return "001|" + sum / 100;
        }
        return "001|0.00";
    }

    /**
     *
     * 获取date内还款总本金，总利息，总罚息，总减免金额
     *
     * @param bank
     * @param date
     * @return
     */
    private List<String> getTotalRepayAmount(String bank, Date date) {

        List<String> resp = new ArrayList<>();
        List<StagePlan> stagePlans = stagePlanService.listByHbRepaidTimeBetweenAndFundStatus(StagePlanStatusEnum.PAY_OFF.name(), new DateTime(date).withTimeAtStartOfDay().toDate(), new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate());
        if (CollectionUtils.isEmpty(stagePlans)) {
            resp.add("002|0.00");
            resp.add("003|0.00");
            resp.add("004|0.00");
            resp.add("005|0.00");
            return resp;
        }
        int totalAmount = stagePlans.stream().map(StagePlan::getTotalAmount).reduce(Integer::sum).orElse(0);
        int totalPrincipal = stagePlans.stream().map(StagePlan::getPrincipal).reduce(Integer::sum).orElse(0);
        int totalInterest = stagePlans.stream().map(StagePlan::getInterest).reduce(Integer::sum).orElse(0);
        BigDecimal tp = new BigDecimal(String.valueOf(totalPrincipal / 100));
        BigDecimal ti = new BigDecimal(String.valueOf(totalInterest / 100));
        BigDecimal fx = new BigDecimal(String.valueOf((totalAmount - totalPrincipal - totalInterest) / 100));
        tp = tp.setScale(2, BigDecimal.ROUND_HALF_UP);
        ti = ti.setScale(2, BigDecimal.ROUND_HALF_UP);
        fx = fx.setScale(2, BigDecimal.ROUND_HALF_UP);
        resp.add("002|" + tp.toString());
        resp.add("003|" + ti.toString());
        resp.add("004|" + fx.toString());
        resp.add("005|0.00");
        return resp;

    }
}
