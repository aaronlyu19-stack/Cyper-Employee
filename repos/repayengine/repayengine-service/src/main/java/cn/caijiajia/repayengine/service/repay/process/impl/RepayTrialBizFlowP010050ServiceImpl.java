package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.couponfront.common.req.CouponVerifyReq;
import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.couponfront.common.vo.StagePlan;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.repayengine.client.feign.CouponfrontClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.util.ConvertUtils;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @desc: 还款试算构建返回报文
 * @date: 2019-08-02 15:35
 * @author: lizhenjie
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayTrialBizFlowP010050ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private CouponfrontClient couponfrontClient;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_TRIAL_PROCESS_NODE_P010050;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayTrialContext repayTrialContext) {

        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        if(CollectionUtils.isEmpty(repayTrialBo.getCouponList())){
            return createSuccessProcessResult();
        }

        CouponVerifyReq req = buildCouponVerifyReq(repayTrialBo);
        CouponVerifyResp resp = couponfrontClient.couponVerity(req);
        RepayTrialResp repayTrialResp = repayTrialContext.getResp();
        repayTrialResp.setCouponVerifyList(buildCouponResp(resp, repayTrialBo));
        return createSuccessProcessResult();
    }

    private List<CouponVerifyResp.CouponVerify> buildCouponResp(CouponVerifyResp resp, RepayTrialBo repayTrialBo){
        List<CouponVerifyResp.CouponVerify> couponVerifyList = resp != null ? resp.getCouponVerifyList() : Lists.newArrayList();
        if(CollectionUtils.isEmpty(couponVerifyList)){
            return Lists.newArrayList();
        }
        List<CouponWrapper> couponWrapperList = repayTrialBo.getCouponList();
        Map<String, CouponWrapper> couponWrapperMap = couponWrapperList.stream().collect(Collectors.toMap(CouponWrapper::getCouponId, Function.identity()));
        if(couponWrapperMap.isEmpty()){
            return couponVerifyList;
        }
        couponVerifyList.forEach(obj -> {
            Coupon coupon = obj.getCoupon();
            CouponWrapper couponWrapper = couponWrapperMap.get(coupon.getCouponId());
            if(couponWrapper != null){
                coupon.setUseConditions(couponWrapper.getUseConditions());
                coupon.setApplyToApp(couponWrapper.getApplyToApp());
            }
        });
        return couponVerifyList;
    }

    /**
     * 构建调用coupoinfront请求入参
     * @param repayTrialBo repayTrialBo
     * @return CouponVerifyReq
     */
    private CouponVerifyReq buildCouponVerifyReq(RepayTrialBo repayTrialBo) {
        List<StagePlan> planVoList = getPlanVoList(repayTrialBo);
        return CouponVerifyReq.builder()
                .couponList(convertCoupon(repayTrialBo.getCouponList()))
                .repayCategory(repayTrialBo.getRepayCategory().name())
                .repayAmount(repayTrialBo.getRepayAmount())
                .stagePlanList(planVoList)
                .build();
    }

    private List<StagePlan> getPlanVoList(RepayTrialBo repayTrialBo) {
        List<StageOrderWrapper.StagePlan> stagePlanList = new ArrayList<>();
        repayTrialBo.getStageOrderWrapperList().forEach(item -> stagePlanList.addAll(item.getStagePlanList()));
        return ConvertUtils.convertByMapper(stagePlanList, StagePlan.class, modelMapper);
    }

    /**
     * coupon 对象转换为校验对象
     */
    private List<Coupon> convertCoupon(List<CouponWrapper> couponWrapperList) {
        List<Coupon> couponList = Lists.newArrayList();
        couponWrapperList.forEach(item -> {
            Coupon coupon = new Coupon();
            coupon.setCouponTypeEnum(item.getType());
            coupon.setCouponId(item.getCouponId());
            couponList.add(coupon);
        });
        return couponList;
    }

}
