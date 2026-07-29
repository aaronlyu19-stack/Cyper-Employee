package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.difference.eleme.entity.mqdto.ElemeNotifOutDTO;
import cn.caijiajia.channelcore.difference.eleme.entity.mqdto.ElemeRepayResultNotifyBo;
import cn.caijiajia.channelcore.difference.eleme.enums.RespElemeSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@RabbitMqHandler(routeName = ElemeSystemConstant.ROUTENAME_CODE, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】饿了么入账结果消息")
public class ElemeRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    static final Joiner joiner = Joiner.on(",");
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICardBasicService cardBasicService;

    @Autowired
    private IRepayNoticeService repayNoticeService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        repayNoticeService.rebackNotice(request);
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("饿了么接收入账结果结果消息 : {}", JSON.toJSON(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<PlanRepayDetail> repayDetailList = request.getRepayDetailList();
        Set<String> orderNoMap = new HashSet();
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            for (PlanRepayDetail repayDetail : repayDetailList) {
                orderNoMap.add(repayDetail.getOrderNo());
            }
            Iterator<String> iterator = orderNoMap.iterator();
            while (iterator.hasNext()) {
                String orderNo = iterator.next();
                //根据订单号获取还款计划信息
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                if (orderInfoResp != null) {
                    //结清更新为结清状态O
                    if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
                        lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
                    }
                    LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                    ElemeRepayResultNotifyBo requestBody = this.convertRepayPlanResponse(lendOrder, request);

                    //推送还款结果
                    ElemeNotifOutDTO notifOut = commonService.egressPost(channel, "repayPlanNotify", requestBody, ElemeNotifOutDTO.class);
                    if (notifOut == null || !RespElemeSysCode.SUCCESS.getCode().equals(notifOut.getCode())) {
                        throw new ServiceException(new RuntimeException(notifOut==null?"饿了么还款结果回调异常":notifOut.getMessasge()));
                    }
                }

            }

        }
        return (RabbitMqProcessResponse) convertToDto(null);

    }

    private ElemeRepayResultNotifyBo convertRepayPlanResponse(LendOrder lendOrder, RepayApplyResultMsg request) {
        ElemeRepayResultNotifyBo elemeRepayPlanResponse = ElemeRepayResultNotifyBo.builder().build();
        elemeRepayPlanResponse.setUserId(lendOrder.getCuid());
        elemeRepayPlanResponse.setLoanOrderNo(lendOrder.getSerial());
        elemeRepayPlanResponse.setRepaymentTime(DateUtil.convertStandardString(request.getFinishedTime()));
        elemeRepayPlanResponse.setRepaymentAmount(request.getSuccessAmount());
        elemeRepayPlanResponse.setRepaymentOrderNo(request.getBizSerial());
        int repaymentInterest = 0;
        int repaymentPenaltyInterest = 0;
        List<PlanRepayDetail> repayDetails = request.getRepayDetailList();
        for (PlanRepayDetail detail : repayDetails) {
            repaymentInterest += detail.getFee();
            repaymentPenaltyInterest += (detail.getInterest() + detail.getLateFee());
        }
        elemeRepayPlanResponse.setRepaymentInterest(repaymentInterest);
        elemeRepayPlanResponse.setRepaymentPenaltyInterest(repaymentPenaltyInterest);

        return elemeRepayPlanResponse;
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
