package cn.caijiajia.channelcore.difference.fql.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepaySubmitHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlMonthRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.fql.exception.FqlBizException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "monthRepaySubmit", describe = "【接口】按月还款")
public class FqlMonthRepaySubmitHandler extends AbsRestFulHandlerService<FqlMonthRepaySubmitRequest, DefaultResponseBody> {

    @Resource
    private RepaySubmitHandlerService repaySubmitHandlerService;

    @Resource
    private ICardBasicService cardBasicService;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private ILendBasicService lendBasicService;

    @Override
    public void verifyParameter(FqlMonthRepaySubmitRequest request) throws BizException {
        return;
    }

    @Override
    public DefaultResponseBody handle(FqlMonthRepaySubmitRequest request) throws ServiceException {

        List<LendOrder> lendOrderList = lendBasicService.queryUnPayOffOrdersByCuidAndChannel(request.getOpenId(), FQL_ROUTENAME);
        if (CollectionUtils.isEmpty(lendOrderList)) {
            throw new FqlBizException("无待还订单");
        }

        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(lendOrderList.get(0).getUid(), null,
                lendOrderList.stream().map(LendOrder::getOrderNo).collect(Collectors.toList()), true);

        Map<String, List<Integer>> stageNoMap = Maps.newHashMap();
        List<String> orderNoList = Lists.newArrayList();
        stageOrderInfoResp.getOrdersInfoList().forEach(ordersInfo -> {
            List<Integer> stageNoList = Lists.newArrayList();
            ordersInfo.getPlanInfoList().forEach(planInfo -> {
                if (request.getRepayList().contains(planInfo.getStagePlanNo()) && planInfo.getRepaymentDate().before(new Date())) {
                    stageNoList.add(planInfo.getStageNo());
                }
            });
            if (CollectionUtils.isNotEmpty(stageNoList)) {
                stageNoMap.put(ordersInfo.getOrderNo(), stageNoList);
                orderNoList.add(ordersInfo.getOrderNo());
            }
        });

        if (CollectionUtils.isEmpty(orderNoList)) {
            throw new FqlBizException("无待还订单");
        }

        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndSerial(request.getOpenId(), FQL_ROUTENAME, request.getCardIndex());

        Map<String, LendOrder> lendOrderMap = lendOrderList.stream().collect(Collectors.toMap(LendOrder::getOrderNo, Function.identity()));

        for (int i = 0; i < orderNoList.size(); i++) {
            String orderNo = orderNoList.get(i);
            RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                    .userId(request.getOpenId())
                    .thirdOrderNo(lendOrderMap.get(orderNo).getSerial())
                    .repaymentId(request.getFqlTransId())
                    .repayFrom(RepayWay.MANUAL_REPAY)
                    .periodNos(StringUtils.join(stageNoMap.get(orderNo), ","))
                    .cardNo(bindCard.getBankCardNo())
                    .mobile(bindCard.getMobile())
                    .certificateNo(bindCard.getIdNo())
                    .userName(bindCard.getName())
                    .extInfo(JSON.toJSONString(request))
                    .build();
            try {
                repaySubmitHandlerService.handle(repaySubmitRequest);
            } catch (Exception e) {
                if (0 == i) {
                    throw e;
                }
            }
        }
        return DefaultResponseBody.builder().result(RespChannelCoreCode.STATUS_P.getCode()).build();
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
