package cn.caijiajia.channelcore.difference.fql.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.lend.OrderStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepayStateEnum;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendQueryRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Objects;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:10
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "lendQuery")
public class FqlLendQueryConvert extends FqlGroovyHttpConvertor {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        FqlLendQueryRequest fqlLendQueryRequest = JSON.parseObject(obj.toString(), FqlLendQueryRequest.class);
        HttpReqContextLocal.get().getArguments().put("fqlLendQueryRequest", fqlLendQueryRequest);
        ValidateUtil.validate(fqlLendQueryRequest);
        return LendQueryRequest.builder()
                .userId(fqlLendQueryRequest.getOpenId())
                .thirdOrderNo(fqlLendQueryRequest.getFqlOrderId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        Object serviceDataOrder = HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
        Object serviceData = HttpReqContextLocal.getArgs().get("serviceData");
        FqlLendQueryRequest fqlLendQueryRequest = (FqlLendQueryRequest) HttpReqContextLocal.getArgs().get("fqlLendQueryRequest");
        OrdersInfo orderInfoResp = (OrdersInfo) serviceData;
        LendOrder lendOrder = (LendOrder) serviceDataOrder;
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(fqlLendQueryRequest.getOpenId(), lendOrder.getChannel(), lendOrder.getBankCardNo());
        FqlLendQueryResponse fqlLendQueryResponse = FqlLendQueryResponse.builder()
                .fqlOrderId(lendOrder.getSerial())
                .partnerOrderId("H" + lendOrder.getSerial())
                .capitalAmount(NumberUtil.fen2YuanDouble(lendOrder.getAmount().intValue()))
                .repayType(90)
                .usage(lendOrder.getPurpose())
                .bankName(Objects.nonNull(bindCard) ? bindCard.getBankName() : null)
                .cardNo(StringUtils.substring(lendOrder.getBankCardNo(), -4))
                .monPay(Objects.nonNull(orderInfoResp) && CollectionUtils.isNotEmpty(orderInfoResp.getPlanInfoList()) ? NumberUtil.fen2YuanDouble(orderInfoResp.getPlanInfoList().get(0).getAmount()) : null)
                .fqNum(lendOrder.getStage())
                .createOrderTime(DateUtil.convert2Str(lendOrder.getCreatedAt(), STANDARD_DATE_TIME_FORMAT))
                .paymentTime(Objects.nonNull(lendOrder.getLentTime()) ? DateUtil.convert2Str(lendOrder.getLentTime(), STANDARD_DATE_TIME_FORMAT) : null)
                .fundProvider("还呗合作持牌机构")
                .loanPlatform("还呗")
                .build();
        convertStatus(lendOrder, fqlLendQueryResponse, orderInfoResp);
        return fqlLendQueryResponse;
    }

    private void convertStatus(LendOrder lendOrder, FqlLendQueryResponse fqlLendQueryResponse, OrdersInfo ordersInfo) {
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
        switch (lendOrderStatusEnum) {
            case LEND_SUCCESS:
            case EXCEED:
                fqlLendQueryResponse.setOrderState(OrderStateEnum.SUCCESS.getCode());
                break;
            case LEND_FAIL:
            case SUBMIT_FAIL:
                fqlLendQueryResponse.setOrderState(OrderStateEnum.FAIL.getCode());
                break;
            case PAY_OFF:
                fqlLendQueryResponse.setOrderState(OrderStateEnum.PAYOFF.getCode());
                break;
            default:
                fqlLendQueryResponse.setOrderState(OrderStateEnum.APPROVING.getCode());
                break;
        }

        if (Objects.nonNull(ordersInfo)) {
            StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(ordersInfo.getLendStatus());
            switch (stageOrderStatus) {
                case EXCEED:
                    fqlLendQueryResponse.setRepayState(RepayStateEnum.EXCEED.getCode());
                    break;
                case PAY_OFF:
                    fqlLendQueryResponse.setRepayState(RepayStateEnum.PAY_OFF.getCode());
                    break;
                default:
                    fqlLendQueryResponse.setRepayState(RepayStateEnum.LENDING.getCode());
                    break;
            }
        }
    }

}