package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleComponentReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleUpdateReq;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Ignore
public class AdjustRuleServiceTest extends BaseTest {

    @Autowired
    private AdjustRuleService adjustRuleService;

    @Test
    public void testCreate() {
        // {"departmentCode":["cb3524cc-a68d-4f75-95d4-f4454ba6df94"],
        // "adjustGroupName":"特殊减免","overdueBeginDay":11,
        // "overdueEndDay":5,"otherRules":[{"component":"FEE","percent":1},
        // {"component":"INTEREST","percent":1},{"component":"LATE_FEE","percent":1},
        // {"component":"WARRANTY_FEE","percent":1}],"m0Rules":[{"component":"FEE","percent":0},
        // {"component":"WARRANTY_FEE","percent":12}]}
        ReserveAdjustRuleReq adjustRuleReq = new ReserveAdjustRuleReq();
        adjustRuleReq.setAdjustGroupName("普通减免");
        adjustRuleReq.setDepartmentCode(Arrays.asList("f2cb08b4-ae9e-4671-b79b-9ffcb99afcbf"));
        adjustRuleReq.setOverdueEndDay(5);
        adjustRuleReq.setOverdueBeginDay(1);
        List<ReserveAdjustRuleComponentReq> m0Rules = new ArrayList<>();
        m0Rules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.FEE).percent(1).build());
        m0Rules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.WARRANTY_FEE).percent(12).build());
        adjustRuleReq.setM0Rules(m0Rules);
        List<ReserveAdjustRuleComponentReq> otherRules = new ArrayList<>();
        otherRules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.FEE).percent(1).build());
        otherRules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.INTEREST).percent(1).build());
        otherRules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.LATE_FEE).percent(1).build());
        otherRules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.WARRANTY_FEE).percent(1).build());
        adjustRuleReq.setOtherRules(otherRules);

        adjustRuleService.create(adjustRuleReq);
    }

    @Test
    public void testUpdate() {
        ReserveAdjustRuleUpdateReq updateReq = new ReserveAdjustRuleUpdateReq();
        List<ReserveAdjustRuleComponentReq> m0Rules = new ArrayList<>();
        m0Rules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.FEE).percent(2).build());
        m0Rules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.WARRANTY_FEE).percent(22).build());
        updateReq.setM0Rules(m0Rules);
        List<ReserveAdjustRuleComponentReq> otherRules = new ArrayList<>();
        otherRules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.FEE).percent(10).build());
        otherRules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.INTEREST).percent(10).build());
        otherRules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.LATE_FEE).percent(10).build());
        otherRules.add(ReserveAdjustRuleComponentReq.builder().component(ComponentsEnum.WARRANTY_FEE).percent(10).build());
        updateReq.setOtherRules(otherRules);
        updateReq.setRuleNo("8bd94803-684a-413e-9c8e-83cf387db975");
        adjustRuleService.update(updateReq);
    }

    public void testUpdateStatus() {
    }
}