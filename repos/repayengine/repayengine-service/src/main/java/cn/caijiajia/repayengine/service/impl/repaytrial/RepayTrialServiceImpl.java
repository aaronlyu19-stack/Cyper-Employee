package cn.caijiajia.repayengine.service.impl.repaytrial;

import cn.caijiajia.couponfront.common.constant.enums.CouponStatusEnum;
import cn.caijiajia.couponfront.common.req.CouponVerifyReq;
import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.couponfront.common.vo.StagePlan;
import cn.caijiajia.feecalculator.common.constant.RepayTrialTypeEnum;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.loan.common.req.repay.RepayTrialReq;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.client.feign.CouponfrontClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayTrialCalculationReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReqV3;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialRespV3;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.service.repay.repaytrial.IRepayTrialService;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RepayTrialServiceImpl implements IRepayTrialService {

    @Autowired
    private LoanClient loanClient;
    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;
    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;
    @Autowired
    private CouponClient couponClient;
    @Autowired
    private AccountClient accountClient;
    @Autowired
    private CouponfrontClient couponfrontClient;
    @Autowired
    private GrayApiConfigs grayApiConfigs;

    /**
     * 还款试算 v1.0.0  头条试算使用
     */
    @Override
    @Deprecated
    public RepayTrialCalculationResp repayTrial(RepayTrialCalculationReq req) {

        RepayTrialCalculationResp repayTrialCalculationResp = new RepayTrialCalculationResp();
        // 分期制，目前账期制还没有做
        if (RepayTrialTypeEnum.STAGE_ORDER.equals(req.getRepayTrialType())) {
            if (CollectionUtils.isEmpty(req.getStagePlanNoList())) {
                throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_TRIAL_ERROR_ABORT, "分期制试算分期列表不能为空");
            }
            List<String> stagePlanNoList = req.getStagePlanNoList();
            RepayTrialReq repayTrialReq = RepayTrialReq
                    .builder()
                    .stagePlanNoList(stagePlanNoList)
                    .uid(req.getUid())
                    .build();
            RepayTrialResp repayTrialResp = loanClient.repayTrialPlans(repayTrialReq);
            if (repayTrialResp != null) {
                BeanUtils.copyProperties(repayTrialResp, repayTrialCalculationResp);
            }
        }
        return repayTrialCalculationResp;
    }

    /**
     * 还款试算 V3.0.0 账期制试算入口
     *
     * @param repayTrialBo 还款试算请求对象
     * @return 还款试算结果
     */
    @Override
    public RepayTrialRespV3 repayTrial4Bill(RepayTrialBoV3 repayTrialBo) {
        //调用底层算费系统进行还款试算，试算结果 BY 优惠券分组
        Map<String, RepaymentTrialRespV3> repaymentTrialRespV3Map = repayTrialPerformer.repayTrial4Bill(repayTrialBo);

        //更新试算涉及的订单信息
        repayTrialV3Tool.refreshRepayTrialBoByStage(repayTrialBo);

        //解析还款试算的结果
        RepayTrialRespV3 repayTrialRespV3 = repayTrialV3Tool.convert2RepayTrialRespV3(repayTrialBo, repaymentTrialRespV3Map, null);

        return repayTrialRespV3;
    }

    /**
     * 还款试算 v3.0.0  统一入口，支持分期制与账期制度
     *
     * @param req 还款试算请求对象
     * @return 还款试算结果
     */
    @Override
    public RepayTrialRespV3 repayTrialV3(RepayTrialReqV3 req) {
        return RepayCategory.isStage(req.getRepayCategory()) ? repayTrial4StageV3(req) : repayTrial4BillV3(req);
    }

    /**
     * 还款试算 V3.0.0 分期制试算入口
     *
     * @param req 还款试算请求对象
     * @return 还款试算结果
     */
    private RepayTrialRespV3 repayTrial4StageV3(RepayTrialReqV3 req) {
        // TODO 基本参数校验
        //初始化试算处理对象
        RepayTrialBoV3 repayTrialBo = repayTrialV3Tool.initRepayTrialBo4Stage(req);

        //调用底层算费系统进行还款试算
        repayTrialPerformer.repayTrial4Stage(repayTrialBo);

        //构造还款试算响应报文
        return repayTrialV3Tool.convert2RepayTrialRespV3(repayTrialBo);
    }


    /**
     * 还款试算 V3.0.0 账期制试算入口
     *
     * @param req 还款试算请求对象
     * @return 还款试算结果
     */
    private RepayTrialRespV3 repayTrial4BillV3(RepayTrialReqV3 req) {

        //初始化试算处理对象
        //处理账期信息，无论上游是以何种方式传入的，统一转换成按照账期试算
        //如果没有传账期号则以传入的分期信息转换为账期为准，传入的分期必须是同一个账期，否则会报错
        RepayTrialBoV3 repayTrialBo = repayTrialV3Tool.initRepayTrialBo4Bill(req);

        //获取用户优惠券信息
        List<CouponWrapper> couponWrapperList = couponClient.getCouponsByUid(req.getUid());

        //获取用户溢缴款信息（默认只有一个优惠券)
        AccountWrapper accountWrapper = accountClient.getActiveDebitOverPayAccountByUid(req.getUid());

        //更新试算处理对象
        repayTrialV3Tool.refreshRepayTrialBo4Bill(req, couponWrapperList, accountWrapper, repayTrialBo);

        //调用底层算费系统进行还款试算，试算结果 BY 优惠券分组
        Map<String, RepaymentTrialRespV3> repaymentTrialRespV3Map = repayTrialPerformer.repayTrial4Bill(repayTrialBo);

        //更新试算涉及的订单信息
        repayTrialV3Tool.refreshRepayTrialBoOrderInfo(repayTrialBo);

        //优惠券可用性校验
        CouponVerifyResp couponVerifyResp = couponVerify(repayTrialBo);

        //log 校验，只是打印log，无业务逻辑
        printLog(repaymentTrialRespV3Map);
        //对订单层实还汇总
        refreshOrderAmt(repayTrialBo);
        //构建试算结果
        return repayTrialV3Tool.convert2RepayTrialRespV3(repayTrialBo, repaymentTrialRespV3Map, couponVerifyResp);
    }

    private void refreshOrderAmt(RepayTrialBoV3 repayTrialBo) {
        List<OrderRepayTrial> orderRepayTrialList = repayTrialBo.getOrderRepayTrialList();
        if(CollectionUtils.isEmpty(orderRepayTrialList)){
            return;
        }
        orderRepayTrialList.forEach(orderRepayTrial -> {
            List<OrderRepayTrial.StageRepayTrial> planRepayTrialList = orderRepayTrial.getPlanRepayTrialList();
            orderRepayTrial.setRealTotPrincipal(planRepayTrialList.stream().filter(item -> item.getPrincipal() != null).mapToInt(OrderRepayTrial.StageRepayTrial::getPrincipal).sum());
            orderRepayTrial.setRealTotFee(planRepayTrialList.stream().filter(item -> item.getFee() != null).mapToInt(OrderRepayTrial.StageRepayTrial::getFee).sum());
            orderRepayTrial.setRealTotWarrantyFee(planRepayTrialList.stream().filter(item -> item.getWarrantyFee() != null).mapToInt(OrderRepayTrial.StageRepayTrial::getWarrantyFee).sum());
            orderRepayTrial.setRealTotEarlySettleFee(planRepayTrialList.stream().filter(item -> item.getEarlySettleFee() != null).mapToInt(OrderRepayTrial.StageRepayTrial::getEarlySettleFee).sum());
            orderRepayTrial.setRealTotLateFee(planRepayTrialList.stream().filter(item -> item.getLateFee() != null).mapToInt(OrderRepayTrial.StageRepayTrial::getLateFee).sum());
            orderRepayTrial.setRealTotInterest(planRepayTrialList.stream().filter(item -> item.getInterest() != null).mapToInt(OrderRepayTrial.StageRepayTrial::getInterest).sum());


        });

    }

    private void printLog(Map<String, RepaymentTrialRespV3> repaymentTrialRespV3Map) {
        List<Integer> couponUseAmtList = Lists.newArrayList();
        repaymentTrialRespV3Map.values().forEach(item -> {
            AtomicInteger couponUseAmt = new AtomicInteger(0);
            item.getRepaymentDetailByDeducts().forEach( repaymentDetailByDeduct -> {
                couponUseAmt.addAndGet(repaymentDetailByDeduct.getCouponUseAmount());
            });
            couponUseAmtList.add(couponUseAmt.get());
        });
    }

    /**
     * 调用 CouponFront 进行优惠券校验
     *
     * @param repayTrialBo c
     * @return 优惠券校验结果
     */
    private CouponVerifyResp couponVerify(RepayTrialBoV3 repayTrialBo) {
        CouponVerifyReq couponVerifyReq = repayTrialV3Tool.convert2CouponVerifyReq(repayTrialBo);

        //获取灰度配置
        List<String> grayUidlist = grayApiConfigs.getGrayCouponFrontUidConfig();

        //灰度内走re自行校验逻辑
        //灰度外走couponfront校验逻辑

        if(CollectionUtils.isEmpty(grayUidlist) || grayUidlist.stream().anyMatch(couponVerifyReq.getUid()::startsWith)){
            List<CouponVerifyResp.CouponVerify> couponVerifyList = com.google.common.collect.Lists.newArrayList();

            List<Coupon> couponList = couponVerifyReq.getCouponList();
            couponList.forEach(item ->{
                CouponVerifyResp.CouponVerify couponVerify =
                        CouponVerifyResp.CouponVerify.builder()
                                .coupon(item)
                                .couponStatus(CouponStatusEnum.NOT_AVAILABLE).build();

                List<StagePlan> sortedPlanList = couponVerifyReq.getStagePlanList().stream()
                        .sorted(Comparator.comparing(StagePlan:: getFirstInterestDate))
                        .sorted(Comparator.comparing(StagePlan:: getStagePlanNo))
                        .collect(Collectors.toList());

                Boolean canUseCoupon = checkPlanAmountCanUseCoupon(couponVerifyReq, sortedPlanList);

                if(canUseCoupon){
                    couponVerify.setCouponStatus(CouponStatusEnum.AVAILABLE);
                }
                couponVerifyList.add(couponVerify);
            });
            return CouponVerifyResp.builder()
                    .couponVerifyList(couponVerifyList)
                    .build();
        }

        return couponfrontClient.couponVerity(couponVerifyReq);
    }

    /**
     * 1 还款日后不可使用优惠券，当天可以使用优惠券
     * 2 金额校验 还款金额大于应还第一期分期的剩余本金即可
     * @param req 还款入参
     * @param sortedPlanList 按起息日排序后的分期列表
     * @return true 可用 false 不可用
     */
    private Boolean checkPlanAmountCanUseCoupon(CouponVerifyReq req, List<StagePlan> sortedPlanList) {

        //还款日后不可使用优惠券，当天可以使用优惠券
        if (verifyRepaymentDay(sortedPlanList)) {
            return false;
        }

        return verifyRepayAmount(req.getRepayAmount(), sortedPlanList);

    }

    /**
     * 校验还款金额是否大于第一期本金
     * @param amount
     * @param sortedPlanList
     * @return
     */
    private Boolean verifyRepayAmount(Integer amount, List<StagePlan> sortedPlanList) {
        StagePlan stagePlan = sortedPlanList.get(0);
        return amount > stagePlan.getLeftPrincipal();
    }

    /**
     * 校验当前日期是否超过还款日，超过还款日则不允许使用优惠券
     * @param sortedPlanList
     * @return
     */
    private boolean verifyRepaymentDay(List<StagePlan> sortedPlanList) {
        Date currentTime = new Date();
        long repaymentDayIsNullCount = sortedPlanList.stream().filter(item -> item.getRepaymentDate() == null).count();
        if (repaymentDayIsNullCount > 0) {
            return true;
        }
        long afterRepaymentDayCount = sortedPlanList.stream()
                .filter(item -> BooleanUtils.isTrue(DateUtil.firstDateAfterSecond(currentTime, item.getRepaymentDate()))
                ).count();
        return afterRepaymentDayCount > 0;
    }


}
