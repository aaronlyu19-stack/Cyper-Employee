package cn.caijiajia.accountingoperation.service.repayreserve;


import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonGroupBo;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveReasonReq;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * 调账分类、原因测试（主要测试操作日志是否可以正常插入）
 * create by fuxiaofei
 * at 2021/9/10 3:43 下午
 */
@Ignore
public class AdjustReasonServiceTest extends BaseTest {

//    @Autowired
//    private AdjustReasonService adjustReasonService;

    /**
     * 调账组新建或修改测试
     */
    @Test
    @Ignore
    public void testCreateOrUpdate() {
        RepayReverseAdjustReasonGroupBo groupBo = new RepayReverseAdjustReasonGroupBo();
        groupBo.setAdjustGroupName("操作日志测试");
        groupBo.setAdjustGroupCode("操作日志测试");
        List<RepayReverseAdjustReasonBo> reasonBoList = new ArrayList<>();
        RepayReverseAdjustReasonBo reasonBo = new RepayReverseAdjustReasonBo();
        reasonBo.setAdjustReasonCode("死亡");
        reasonBo.setAdjustReasonName("死亡");
        reasonBoList.add(reasonBo);
        groupBo.setReasonBoList(reasonBoList);
//        Pair<Boolean, AdjustReasonGroupWithBLOBs> result = adjustReasonService.createOrUpdate(groupBo);
        // 第一次执行为新增
//        assert (result.getKey());
        // 第二次执行为修改
//        assert (!result.getKey());
    }

    @Test
    @Ignore
    public void testCreateOrUpdateReason() {
        ReserveReasonReq reason = new ReserveReasonReq();
        reason.setAdjustReasonName("操作日志测试");
        reason.setStatus("DISABLE");
//        Pair<Boolean, AdjustReason> result = adjustReasonService.createOrUpdateReason(reason);
        // 第一次执行为新增
//        assert (result.getKey());
        // 第二次执行为修改
//        assert (!result.getKey());
    }
}