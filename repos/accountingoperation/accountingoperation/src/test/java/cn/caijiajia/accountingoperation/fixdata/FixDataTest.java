package cn.caijiajia.accountingoperation.fixdata;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.excel.ExcelService;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Ignore
public class FixDataTest extends BaseTest {
    @Autowired
    private ExcelService excelService;

    private static final String SQL ="INSERT INTO `accountingoperation`.`batch_fix_data` (`fix_type`,`fix_data`,`status`)VALUES('ACCOUNT_ADJUST','%s','INIT');";

    @Test
    //@Ignore
    public void accountFix0316() {
        String no = "ACCOUNT_ADJUST_SYS_20200316_";
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("fix_account.xlsx");
        List<ExFix> fixes = excelService.readExcel(in, ExFix.class, 100,false);
        fixes.forEach(it -> it.setOrderNo(it.getStagePlan().substring(0, it.getStagePlan().length() - 4)));
        Map<String, List<ExFix>> map = fixes.stream().collect(Collectors.groupingBy(it -> it.getOrderNo()));

        Integer index = 1;
        System.out.println("****begin*****");
        for (String key : map.keySet()) {
            AccountAdjustOrderReq orderReq = buildOrderReq(no + index, key, map.get(key));
            System.out.println(String.format(SQL,JSON.toJSON(orderReq)));
            index++;
        }
        System.out.println("****end*****");
    }

    private AccountAdjustOrderReq buildOrderReq(String searial,
                                                String orderNo,
                                                List<ExFix> plans) {
        AccountAdjustOrderReq orderReq = new AccountAdjustOrderReq();
        orderReq.setAdjustSerial(searial);
        orderReq.setOrderNo(orderNo);
        orderReq.setPlanList(Lists.newArrayList());
        for(ExFix fix: plans){
            AccountAdjustOrderDirectionEnum directionEnum = "调增".equalsIgnoreCase(fix.getDirection())
                    ? AccountAdjustOrderDirectionEnum.UP : AccountAdjustOrderDirectionEnum.DOWN;
            AccountAdjustOrderReq.AdjustPlan adjustPlan = buildPlan(fix.getStagePlan(), directionEnum, ComponentsEnum.valueOf(fix.getComponent()),
                    new BigDecimal(fix.getAmount()).setScale(2).multiply(new BigDecimal(100)).intValue());
            orderReq.getPlanList().add(adjustPlan);
        }
        return orderReq;

    }

    private AccountAdjustOrderReq.AdjustPlan buildPlan(String stagePlanNo,
                                                       AccountAdjustOrderDirectionEnum direction,
                                                       ComponentsEnum components,
                                                       Integer amount) {
        AccountAdjustOrderReq.AdjustPlan plan = new AccountAdjustOrderReq.AdjustPlan();
        plan.setStagePlanNo(stagePlanNo);
        AccountAdjustOrderReq.AdjustDetail detail = new AccountAdjustOrderReq.AdjustDetail();
        detail.setAmount(amount);
        detail.setComponents(components);
        detail.setDirection(direction);
        plan.setAdjustDetails(Lists.newArrayList(detail));
        return plan;
    }
}
