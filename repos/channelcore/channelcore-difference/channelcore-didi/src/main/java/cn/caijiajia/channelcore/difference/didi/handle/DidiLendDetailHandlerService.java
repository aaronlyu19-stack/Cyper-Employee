package cn.caijiajia.channelcore.difference.didi.handle;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendDetailQueryRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendDetailQueryResponse;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendTrialResponse;
import cn.caijiajia.channelcore.difference.didi.service.DidiLendInfoService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

import static cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant.EXCEED_STATUS_M0;

@RestFulHandler(name = "lendDetailQuery", describe = "【接口】借款记录详情查询")
public class DidiLendDetailHandlerService extends AbsRestFulHandlerService<DidiLendDetailQueryRequest, DidiLendDetailQueryResponse> {

    @Resource
    private ILendBasicService lendBasicService;

    @Autowired
    private RepayPlanServiceImpl repayPlanService;

    @Autowired
    private DidiLendInfoService didiLendInfoService;

    @Override
    public void verifyParameter(DidiLendDetailQueryRequest request) throws BizException {

    }

    @Override
    public DidiLendDetailQueryResponse handle(DidiLendDetailQueryRequest request) throws ServiceException {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getLoanOrderId(), DidiSystemConstant.RouteName_Code);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(lendOrder).map(LendOrder::getUid).orElse(""));
        //查询还款计划
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

        DidiLendDetailQueryResponse response = new DidiLendDetailQueryResponse();
        response.setLoanOrderId(request.getLoanOrderId());
        response.setStatus(didiLendInfoService.getLendStatus(lendOrder.getLoanStatus()));
        response.setClearFlag(LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())?1:0);
        response.setOverdueFlag(EXCEED_STATUS_M0.equals(orderInfoResp.getExceedStatus())?0:1);
        response.setTotalDuration(lendOrder.getStage());

        Map repayInfos=didiLendInfoService.getRepayPlanInfos(request.getLoanOrderId(),orderInfoResp);

        //总贷款金额，单位分
        response.setTotalLoanAmountInfo(repayInfos.get("totalLoanAmountInfo") == null ? null :(DidiLendTrialResponse.AmountInfo)repayInfos.get("totalLoanAmountInfo"));

        // 总已还金额
        response.setTotalPaidAmountInfo(repayInfos.get("totalPaidAmountInfo") == null ? null :(DidiLendTrialResponse.AmountInfo)repayInfos.get("totalPaidAmountInfo"));

        // 总待还金额
        response.setTotalNeedPayAmountInfo(repayInfos.get("totalNeedPayAmountInfo") == null ? null :(DidiLendTrialResponse.AmountInfo)repayInfos.get("totalNeedPayAmountInfo"));

        response.setLoanOrderTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(lendOrder.getCreatedAt()));
        response.setLoanIssueTime(lendOrder.getLentTime()==null?"":new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(lendOrder.getLentTime()));
        response.setInterestType(2);

        //日利率
        response.setDailyInterestRate(NumberUtil.transNum(orderInfoResp.getAnnualFeeRate(), BigDecimal.valueOf(365),BigDecimal.valueOf(10000)));

        //日罚息利率
        response.setDailyPenaltyRate(NumberUtil.transNum(orderInfoResp.getInterestRate(), BigDecimal.valueOf(1),BigDecimal.valueOf(10000)));

        //年利率
        response.setYearInterestRate(NumberUtil.transNum(orderInfoResp.getAnnualFeeRate(), BigDecimal.valueOf(1),BigDecimal.valueOf(10000)) );

        //年罚息利率
        response.setYearPenaltyRate(NumberUtil.transNum(orderInfoResp.getInterestRate(), BigDecimal.valueOf(1),BigDecimal.valueOf(3650000)));

        response.setAccountNo(lendOrder.getBankCardNo());
        response.setAccountCode(lendOrder.getBankName());
        response.setAccountName(lendOrder.getBankName());
        //还款计划列表
        response.setRepayPlanList(JSONArray.parseArray(JSONObject.toJSONString(repayInfos.get("repayPlanList")), DidiLendDetailQueryResponse.RepayPlan.class));

        return response;
    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }



}
