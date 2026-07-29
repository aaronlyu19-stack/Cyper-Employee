package cn.caijiajia.fundcore.service.standard.repay.analyse2marker;


import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.repay.RepayFlowContextConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.repay.RepaySceneEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CheckNeedRepayTrailServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @desc ：还款场景分析 并且标记
 * @auth ：majc
 * @date ：2024/5/11
 **/
@Slf4j
@Component
public class FundStandardRepayAnalyse2Marker {

    @Autowired
    private CommonRepayCheckService commonRepayCheckService;
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private List<ICheckNeedRepayTrailService> serviceList;
    @Autowired
    private CheckNeedRepayTrailServiceImpl defaultService;


    /**
     * 分析数据 并标记
     *
     * @param repayTransBo
     */
    public void analyse2Marker(RepayTransBo repayTransBo) {
        try {
            JSONObject dataJson = repayTransBo.getDataJson();
            if (dataJson == null) {
                dataJson = new JSONObject();
            }
            // 还款场景
            dataJson.put(RepayFlowContextConstant.REPAY_SCENE, getRepayScene(repayTransBo));
            repayTransBo.setDataJson(dataJson);
            oldFlowDataMarker(repayTransBo);
        } catch (Exception e) {
            log.warn("FundStandardRepayAnalyse2Marker,setRepayParam异常:{}", JSONObject.toJSONString(repayTransBo), e);
        }

    }

    /**
     * 设置上下文
     *
     * @param repayTransBo
     * @return
     */
    public void oldFlowDataMarker(RepayTransBo repayTransBo) {
        try {
            BankEnum bankEnum = BankEnum.valueOf(repayTransBo.getBank());
            ICheckNeedRepayTrailService service = ServiceSupportUtils.getAnalysisService(serviceList, bankEnum, defaultService);
            service.dataMarker(repayTransBo);
        } catch (Exception e) {
            log.warn("FundStandardRepayAnalyse2Marker处理异常:{}", JSONObject.toJSONString(repayTransBo), e);
        }
    }

    private String getRepayScene(RepayTransBo repayTransBo) {
        if (commonRepayCheckService.isSettleAdvance(repayTransBo)) {
            repayTransBo.setSettle(true);
            return RepaySceneEnum.ADVANCE.name();
        }
        if (CollectionUtils.isNotEmpty(repayTransBo.getStageNoList()) && repayTransBo.getStageNoList().size() == 1) {
            StagePlan plan = stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), repayTransBo.getStageNoList().get(0));
            boolean overdue = stagePlanService.isOverdue(plan);
            return overdue ? RepaySceneEnum.OVERDUE.name() : RepaySceneEnum.ON_TIME.name();
        }
        return RepaySceneEnum.ON_TIME.name();
    }
}
