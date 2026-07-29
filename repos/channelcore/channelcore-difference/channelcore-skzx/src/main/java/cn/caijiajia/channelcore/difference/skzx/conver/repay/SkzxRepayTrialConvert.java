package cn.caijiajia.channelcore.difference.skzx.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayTrialRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayTrialResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 360数科智信还款试算转换器
 *
 * @author wuxiaoxing
 * @date 2022/10/26 18:19
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "repayTrial")
public class SkzxRepayTrialConvert extends SkzxGroovyHttpConvertor {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private ILendQueryService lendQueryService;

    @Autowired
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        SkzxRepayTrialRequest skzxRepayTrialRequest = JSON
                .parseObject(obj.toString(), SkzxRepayTrialRequest.class);
        HttpReqContextLocal.get().getArguments().put("skzxRepayTrialRequest", skzxRepayTrialRequest);
        ValidateUtil.validate(skzxRepayTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(skzxRepayTrialRequest.getUserId(), channel);
        if (Objects.isNull(ua)) {
            throw new ParamConvertException("平台授信流水号参数不合法");
        }
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(skzxRepayTrialRequest.getLoanApplyNo(), SystemConstant.SKZX_ROUTENAME);
        if (Objects.isNull(lendOrder)) {
            throw new ParamConvertException("申请单号参数不合法");
        }
        LendQueryReq lendQueryReq = new LendQueryReq();
        lendQueryReq.setUid(lendOrder.getUid());
        lendQueryReq.setOrderNo(lendOrder.getOrderNo());
        OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);
        if (Objects.isNull(ordersInfo)) {
            throw new ParamConvertException("申请单号参数不合法");
        }
        String periodNos;
        if ("2".equals(skzxRepayTrialRequest.getRepayType())) {
            periodNos = "all";
        } else {
            List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList().stream()
                    .filter(e -> !StagePlanStatus.PAY_OFF.name().equals(e.getLendStatus()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(planInfoList)) {
                periodNos = planInfoList.stream()
                        .sorted(Comparator.comparing(OrdersInfo.PlanInfo::getStageNo))
                        .collect(Collectors.toList())
                        .get(0).getStageNo().toString();
            } else {
                throw new ParamConvertException("无待还分期");
            }
        }
        return RepayTrialRequest.builder()
                .userId(ua.getCuid())
                .thirdOrderNo(skzxRepayTrialRequest.getLoanApplyNo())
                .periodNos(periodNos)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        RepayTrialResponse repayTrialResponse = (RepayTrialResponse) obj;
        SkzxRepayTrialRequest skzxRepayTrialRequest = (SkzxRepayTrialRequest) HttpReqContextLocal.getArgs().get("skzxRepayTrialRequest");
        return SkzxRepayTrialResponse.builder()
                .userId(repayTrialResponse.getUserId())
                .repayApplyNo(skzxRepayTrialRequest.getRepayApplyNo())
                .result(ResultStatusEnum.SUCCESS.getCode())
//                .reasonCode()
//                .reasonMsg()
//                .amtGuide()
                .totalAmt(NumberUtil.fen2Yuan(repayTrialResponse.getAmount()))
                .prinAmt(NumberUtil.fen2Yuan(repayTrialResponse.getPrincipal()))
                .intAmt(NumberUtil.fen2Yuan(repayTrialResponse.getFee()))
                .ointAmt(NumberUtil.fen2Yuan(repayTrialResponse.getInterest()))
                .feeAmt(NumberUtil.fen2Yuan(repayTrialResponse.getPrepaymentFee()))
                .lateFeeAmt(NumberUtil.fen2Yuan(repayTrialResponse.getLateFee()))
                .otherAmt(NumberUtil.fen2Yuan(repayTrialResponse.getAmcFee()))
                .guaranteeAmt(NumberUtil.fen2Yuan(repayTrialResponse.getWarrantyFee()))
//                .adviceAmt()
//                .insureAmt()
//                .deductAmt()
                .certificationCode("REPAY_" + repayTrialResponse.getSerial())
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        SkzxRepayTrialRequest skzxRepayTrialRequest = (SkzxRepayTrialRequest) HttpReqContextLocal.getArgs().get("skzxRepayTrialRequest");
        return SkzxRepayTrialResponse.builder()
                .userId(skzxRepayTrialRequest.getUserId())
                .repayApplyNo(skzxRepayTrialRequest.getRepayApplyNo())
                .result(ResultStatusEnum.FAIL.getCode())
                .reasonMsg(throwable.getMessage())
                .certificationCode("REPAY_" + skzxRepayTrialRequest.getRepayApplyNo())
                .build();
    }
}
