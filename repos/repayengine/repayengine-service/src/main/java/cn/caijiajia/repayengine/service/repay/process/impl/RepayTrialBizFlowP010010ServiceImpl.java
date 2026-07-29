package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.route.grayroute.GrayRoute;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * @desc：数据转换 请求入参->还款试算BO
 * @date：2019-08-02 15:35
 * @author：lizhenjie
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayTrialBizFlowP010010ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_TRIAL_PROCESS_NODE_P010010;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayTrialContext repayTrialContext) {
        RepayTrialReq repayTrialReq = repayTrialContext.getReq();
        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        if(repayTrialBo == null){
            repayTrialBo = RepayTrialBo.builder().build();
            repayTrialContext.setBo(repayTrialBo);
        }
        repayTrialBo.setRepayCategory(repayTrialReq.getRepayCategory());
        repayTrialBo.setRepayAmount(repayTrialReq.getRepayAmount());
        repayTrialBo.setUid(repayTrialContext.getUid());
        repayTrialBo.setBizSerial(repayTrialContext.getBizSerial());
        repayTrialBo.setRepayWay(repayTrialContext.getRepayWay());
        repayTrialBo.setSelectedCouponId(repayTrialContext.getSelectedCouponId());
        repayTrialBo.setSelectedOverPayAmount(repayTrialContext.getSelectedOverPayAmount());
        repayTrialBo.setSceneCode(repayTrialReq.getSceneCode());
        repayTrialContext.setSelectedCouponId(null);
        repayTrialContext.setSelectedOverPayAmount(null);

        // 试算增加默认值，已满足灰度
        Map<String, Object> ruleMap = configs.getGrayRouteUseBizFlow();
        if(!ruleMap.isEmpty()){
            List<String> repayTypeList = (List<String>) ruleMap.get(GrayRoute.GRAY_ROUTE_REPAY_TYPE);//分期
            List<String> repayWayList = (List<String>) ruleMap.get(GrayRoute.GRAY_ROUTE_REPAY_WAY);//主动
            repayTrialContext.setRepayWay(RepayWay.valueOf(repayWayList.get(0)));
            repayTrialContext.setRepayType(RepayType.valueOf(repayTypeList.get(0)));
        }

        return createSuccessProcessResult();
    }
}
