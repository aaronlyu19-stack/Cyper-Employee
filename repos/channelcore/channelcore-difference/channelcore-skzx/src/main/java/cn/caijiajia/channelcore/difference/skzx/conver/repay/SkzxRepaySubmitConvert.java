package cn.caijiajia.channelcore.difference.skzx.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.RepayStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepaySubmitResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 14:58
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "repaySubmit")
public class SkzxRepaySubmitConvert extends SkzxGroovyHttpConvertor {

    @Autowired
    private ILendQueryService lendQueryService;

    @Autowired
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        SkzxRepaySubmitRequest skzxRepaySubmitRequest = JSON.parseObject(obj.toString(), SkzxRepaySubmitRequest.class);
        HttpReqContextLocal.get().getArguments().put("skzxRepaySubmitRequest", skzxRepaySubmitRequest);
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(skzxRepaySubmitRequest.getLoanApplyNo(), SystemConstant.SKZX_ROUTENAME);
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
        if ("2".equals(skzxRepaySubmitRequest.getRepayType())) {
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
        return RepaySubmitRequest.builder()
                .userId(skzxRepaySubmitRequest.getUserId())
                .thirdOrderNo(skzxRepaySubmitRequest.getLoanApplyNo())
                .repaymentId(skzxRepaySubmitRequest.getRepayApplyNo())
                .cardNo(skzxRepaySubmitRequest.getBankCardInfo().getBankCardNo())
                .periodNos(periodNos)
                .extInfo(JSON.toJSONString(skzxRepaySubmitRequest))
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        SkzxRepaySubmitRequest skzxRepaySubmitRequest = (SkzxRepaySubmitRequest) HttpReqContextLocal.getArgs().get("skzxRepaySubmitRequest");
        return SkzxRepaySubmitResponse.builder()
                .userId(skzxRepaySubmitRequest.getUserId())
                .repayApplyNo(skzxRepaySubmitRequest.getRepayApplyNo())
                .partnerRepayNo(skzxRepaySubmitRequest.getPartnerLoanNo())
                .result(ResultStatusEnum.SUCCESS.getCode())
//                .reasonCode()
//                .reasonMsg()
                .repayStatus(RepayStatusEnum.PROCESSING.getCode())
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        SkzxRepaySubmitRequest skzxRepaySubmitRequest = (SkzxRepaySubmitRequest) HttpReqContextLocal.getArgs().get("skzxRepaySubmitRequest");
        return SkzxRepaySubmitResponse.builder()
                .userId(skzxRepaySubmitRequest.getUserId())
                .repayApplyNo(skzxRepaySubmitRequest.getRepayApplyNo())
                .partnerRepayNo(skzxRepaySubmitRequest.getPartnerLoanNo())
                .result(ResultStatusEnum.FAIL.getCode())
//                .reasonCode()
                .reasonMsg(throwable.getMessage())
                .repayStatus(RepayStatusEnum.FAIL.getCode())
                .build();
    }
}
