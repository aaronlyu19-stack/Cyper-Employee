package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.constant.ErrorResponseConstants;
import cn.caijiajia.accountingoperation.constant.StageOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Date:2019/1/15
 * Time:下午3:07
 *
 * @author:lilongsheng
 */
@Service
public class StageService {

    public void checkDeductOrderStatus(String orderStatus) {
        if (isWriteOffStageOrder(orderStatus)) {
            String describe = StageOrderStatusEnum.valueOf(orderStatus).getDescribe();
            throw new CjjClientException(ErrorResponseConstants.STAGE_ORDER_WRITE_OFF_CODE, "该订单为" + describe + "订单，不予操作");
        }
    }

    public boolean isWriteOffStageOrder(String status) {
        List<String> stageOrderStatus = Lists.newArrayList(
                StageOrderStatusEnum.WRITING_OFF.toString(),
                StageOrderStatusEnum.WRITE_OFF.toString(),
                StageOrderStatusEnum.SOLD.toString());
        return stageOrderStatus.contains(status);

    }

    public void checkDeductStagePlanStatus(String planStatus) {
        if (isWriteOffStagePlan(planStatus)) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_PLAN_WRITE_OFF_CODE, "有出让或核销分期计划存在，不予操作");
        }
    }

    public boolean isWriteOffStagePlan(String status) {
        List<String> stagePlanStatus = Lists.newArrayList(
                StagePlanStatusEnum.WRITING_OFF.toString(),
                StagePlanStatusEnum.WRITE_OFF.toString(),
                StagePlanStatusEnum.SOLD.toString());
        return stagePlanStatus.contains(status);

    }

    /**
     * 过滤核销、出让、退汇
     * @param status
     * @return
     */
    public boolean isWriteOffStagePlanNew(String status) {
        List<String> stagePlanStatus = Lists.newArrayList(
                StagePlanStatusEnum.WRITING_OFF.toString(),
                StagePlanStatusEnum.WRITE_OFF.toString(),
                StagePlanStatusEnum.SOLD.toString(),
                StagePlanStatusEnum.FAILED.toString());
        return stagePlanStatus.contains(status);

    }
}
