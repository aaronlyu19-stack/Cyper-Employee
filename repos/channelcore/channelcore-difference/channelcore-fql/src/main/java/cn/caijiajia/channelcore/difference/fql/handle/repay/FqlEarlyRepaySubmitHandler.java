package cn.caijiajia.channelcore.difference.fql.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepaySubmitHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlEarlyRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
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
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "earlyRepaySubmit", describe = "【接口】提前还款")
public class FqlEarlyRepaySubmitHandler extends AbsRestFulHandlerService<FqlEarlyRepaySubmitRequest, DefaultResponseBody> {

    @Resource
    private RepaySubmitHandlerService repaySubmitHandlerService;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private LoanDelegator loanDelegator;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(FqlEarlyRepaySubmitRequest request) throws BizException {
        return;
    }

    @Override
    public DefaultResponseBody handle(FqlEarlyRepaySubmitRequest fqlEarlyRepaySubmitRequest) throws ServiceException {
        //  先用confplus, 否则需要查询拿到uid
        if (1 == configsUtil.fetchChannelConfigV1(FQL_ROUTENAME).getRepayConfig().getCanPrepay()) {
            throw new ParamConvertException("暂不支持提前结清");
        }

        List<LendOrder> lendOrderList = lendBasicService.queryUnPayOffOrdersByCuidAndChannel(fqlEarlyRepaySubmitRequest.getOpenId(), FQL_ROUTENAME);

        if (CollectionUtils.isEmpty(lendOrderList)) {
            throw new ParamConvertException("无待还订单");
        }

        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(lendOrderList.get(0).getUid(), null,
                lendOrderList.stream().map(LendOrder::getOrderNo).collect(Collectors.toList()), true);

        List<String> orderNoList = Lists.newArrayList();

        stageOrderInfoResp.getOrdersInfoList().forEach(ordersInfo ->
                ordersInfo.getPlanInfoList().forEach(planInfo -> {
                    if (fqlEarlyRepaySubmitRequest.getRepayList().contains(planInfo.getStagePlanNo())
                            && !StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus())
                            && !orderNoList.contains(ordersInfo.getOrderNo())) {
                        orderNoList.add(ordersInfo.getOrderNo());
                    }
                }));

        if(CollectionUtils.isEmpty(orderNoList)){
            throw new ParamConvertException("无待还订单");
        }

        Map<String, LendOrder> lendOrderMap = lendOrderList.stream().collect(Collectors.toMap(LendOrder::getOrderNo, Function.identity()));

        for (int i = 0; i < orderNoList.size(); i++) {
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndSerial(fqlEarlyRepaySubmitRequest.getOpenId(), FQL_ROUTENAME,
                    fqlEarlyRepaySubmitRequest.getCardIndex());
            RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                    .userId(fqlEarlyRepaySubmitRequest.getOpenId())
                    .thirdOrderNo(lendOrderMap.get(orderNoList.get(i)).getSerial())
                    .repaymentId(fqlEarlyRepaySubmitRequest.getFqlTransId())
                    .repayFrom(RepayWay.MANUAL_REPAY)
                    .cardNo(bindCard.getBankCardNo())
                    .mobile(bindCard.getMobile())
                    .userName(bindCard.getName())
                    .certificateNo(bindCard.getIdNo())
                    .periodNos("all")
                    .extInfo(JSON.toJSONString(fqlEarlyRepaySubmitRequest))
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
