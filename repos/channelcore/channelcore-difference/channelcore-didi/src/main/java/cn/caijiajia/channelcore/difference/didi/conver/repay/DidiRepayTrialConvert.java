package cn.caijiajia.channelcore.difference.didi.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.AmountInfo;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayTrialRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialTotalResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "repayTrial")
public class DidiRepayTrialConvert extends DidiGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiRepayTrialRequest didiRepayTrialRequest = JSON.parseObject(obj.toString(), DidiRepayTrialRequest.class);
        ValidateUtil.validate(didiRepayTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(didiRepayTrialRequest.getLoanOrderId(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        RepayTrialRequest repayTrialRequest = RepayTrialRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(didiRepayTrialRequest.getLoanOrderId())
                .periodNos(didiRepayTrialRequest.getRepayType() == 2 ? "all" : didiRepayTrialRequest.getLoanNumbers().split(",")[0])
                .build();
        return repayTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        DidiRepayTrialResponse didiRepayTrialResponse = convertRepayTrialResponse((RepayTrialResponse) obj);
        return didiRepayTrialResponse;
    }

    private DidiRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        DidiRepayTrialResponse didiResponse = new DidiRepayTrialResponse();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            didiResponse.setLoanOrderId(response.getThirdOrderNo());
            didiResponse.setTotalRepayAmountInfo(
                    AmountInfo.builder()
                            .totalAmount(response.getAmount())
                            .principal(response.getPrincipal())
                            .interest(response.getFee())
                            .principalPenalty(response.getLateFee() + response.getInterest())
                            .guaranteeFee(response.getWarrantyFee())
                            .advanceClearFee(response.getPrepaymentFee())
                            .build()
            );
            List<DidiRepayTrialResponse.RepayDetail> repayDetails = new ArrayList<>();
            didiResponse.setRepayDetails(repayDetails);
            RepayTrialTotalResp repayTrialTotalResp = (RepayTrialTotalResp) HttpReqContextLocal.get().getArguments().get("serviceData");
            List<RepayTrialResp.StageRepayTrial> planRepayTrialList = repayTrialTotalResp.getPlanRepayTrialList();
            for (RepayTrialResp.StageRepayTrial plan : planRepayTrialList) {
                DidiRepayTrialResponse.RepayDetail detail = new DidiRepayTrialResponse.RepayDetail();
                detail.setLoanNumber(plan.getStageNo());
                detail.setRepayAmountInfo(
                        AmountInfo.builder()
                                .totalAmount(plan.getTotalAmount())
                                .principal(plan.getPrincipal())
                                .interest(plan.getFee())
                                .principalPenalty(plan.getLateFee() + plan.getInterest())
                                .guaranteeFee(plan.getWarrantyFee())
                                .advanceClearFee(plan.getEarlySettleFee())
                                .build()

                );
                repayDetails.add(detail);
            }

        }
        return didiResponse;
    }


}
