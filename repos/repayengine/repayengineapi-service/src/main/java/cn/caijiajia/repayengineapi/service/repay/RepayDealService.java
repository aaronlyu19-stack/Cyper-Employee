package cn.caijiajia.repayengineapi.service.repay;

import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayStagePlan;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.RiskActClientService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 还款处理
 * @description: 还款处理
 * @author: wuqingwu
 * @create: 2024/09/24 20:21
 */
@Component
@Slf4j
public class RepayDealService {

    @Autowired
    private RepayApplyService repayApplyService;

    @Autowired
    private LoanCoreClientService loanCoreClientService;
    @Autowired
    private RiskActClientService riskActClientService;


    /**
     * 还款申请置为提交失败并进行订单解锁
     * @param uid 用户标识
     * @param bizSerial 还款申请流水号
     * @param msg 失败描述
     */
    public void initAbortAndUnlock(String uid,String bizSerial, String msg){
        repayApplyService.initAbortByBizSerial(bizSerial,msg);
        loanCoreClientService.cancelRepayPlans(uid,bizSerial);
    }


    /**
     * 保存还款记录。订单明细
     * @param req 请求对象
     */
    public void synRepayInit(SynRepaySubmitReq req) {
        RepayApply repayApply = RepayMapping.INSTANCE.convertRepayApply(req);
        List<RepayStagePlan> stagePlans = RepayMapping.INSTANCE.convertStagePlans(req.getStagePlanItemList());
        Map<String, String> extMap = ObjectUtils.defaultIfNull(repayApply.getExtInfoMap(),Maps.newHashMap());
        extMap.put(CommonConst.STAGE_PLAN_COMPONENT_LIST, JSON.toJSONString(stagePlans));
        repayApply.setExtInfoMap(extMap);
        repayApply.setRepayStatus(RepayStatus.INIT);
        repayApply.setRepayType(RepayCategory.STAGE);
        if(BooleanUtils.isFalse(req.getRecoverLimit())){
            repayApply.setRepayStatus(RepayStatus.SUCCESS);
            repayApply.setRepaySuccessAmount(repayApply.getRepayAmount());
        }
        repayApplyService.insertRepay(repayApply);
    }

    /**
     * 调整额度并更新数据库状态
     * @param bizSerial 还款流水号
     * @return 响应
     */
    public void recoverLimit(String bizSerial) {

        RepayApply repayApply = repayApplyService.getByBizSerial(bizSerial, true);
        try {
            String stagePlanStr = repayApply.getExtInfoMap().get(CommonConst.STAGE_PLAN_COMPONENT_LIST);
            if(StringUtils.isBlank(stagePlanStr)){
                throw REExceptionUtil.newServerException(ErrorCode.REPAY_AMOUNT_ERROR);
            }
            //待恢复额度的订单信息
            List<RepayStagePlan> stagePlans = JSON.parseArray(stagePlanStr, RepayStagePlan.class);

            riskActClientService.recoverLimit(stagePlans,repayApply);
            //更新数据库
            repayApplyService.updateAmountAndStatus(bizSerial,repayApply.getRepayAmount(),RepayStatus.SUCCESS);
        } catch (Exception e){
            log.error("额度恢复异常:{}",e.getMessage());
            //更新数据库
            repayApplyService.initAbortByBizSerial(bizSerial,e.getMessage());
        }

    }
}
