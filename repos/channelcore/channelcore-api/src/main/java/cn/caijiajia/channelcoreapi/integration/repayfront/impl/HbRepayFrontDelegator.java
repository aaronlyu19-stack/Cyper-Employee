package cn.caijiajia.channelcoreapi.integration.repayfront.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.repayfront.IRepayFrontDelegator;
import cn.caijiajia.repayfront.common.req.RepaymentCheckReq;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.repayfront.feignclient.RepayFrontFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 数禾账务维度还款校验
 *
 * @author: wuqingwu
 * @create: 2025/02/14 11:30
 */
@Slf4j
@Component
public class HbRepayFrontDelegator extends BaseHbDelegator implements IRepayFrontDelegator {

    @Autowired
    private RepayFrontFeignClient repayFrontFeignClient;

    @Override
    public RepayCheckResultBO repayCheck(String bizSerial, StageOrderBO stageOrderBO, List<Integer> stages) {
        return super.apply(() -> {
            //请求对象
            RepayOrderVo repayOrderVo = new RepayOrderVo();
            repayOrderVo.setOrderNo(stageOrderBO.getOrderNo());
            repayOrderVo.setUid(stageOrderBO.getUid());
            repayOrderVo.setAssetId(stageOrderBO.getAssetId());
            repayOrderVo.setBank(stageOrderBO.getAssetBank());
            //分期明细
            List<StagePlanVo> stagePlanVos = stageOrderBO.getStagePlanBos().stream()
                    .filter(v -> stages.contains(v.getStageNo()))
                    .map(stagePlanBO -> StagePlanVo.builder()
                            .planNo(stagePlanBO.getStagePlanNo())
                            .stageNo(stagePlanBO.getStageNo())
                            .leftAmount(stagePlanBO.getUnpaidAmount())
                            .repayAmount(stagePlanBO.getUnpaidAmount())
                            .build()).collect(Collectors.toList());
            repayOrderVo.setStagePlanVos(stagePlanVos);
            // 还款校验
            RepaymentCheckReq repaymentCheckReq = RepaymentCheckReq.builder()
                    .bizSerial(bizSerial)
                    .uid(stageOrderBO.getUid())
                    .repayOrderVoList(Lists.newArrayList(repayOrderVo))
                    .build();
            RepaymentCheckResp repaymentCheckResp = repayFrontFeignClient.repayCheck(repaymentCheckReq);
            if (repaymentCheckResp == null) {
                throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
            }
            RepayCheckResultBO repayCheckResultBO = new RepayCheckResultBO().setCheckResult(repaymentCheckResp.isResult());
            if (!repaymentCheckResp.isResult() && CollectionUtils.isNotEmpty(repaymentCheckResp.getRefusedRepayPlanVos())) {
                repayCheckResultBO.setMsg(repaymentCheckResp.getRefusedRepayPlanVos().get(0).getMsg());
            }
            return repayCheckResultBO;
        });
    }

    @Override
    protected String callError() {
        return CallError.CALL_REPAY_FRONT_ERROR.getMsg();
    }


}
