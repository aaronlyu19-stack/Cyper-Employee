package cn.caijiajia.channelcore.difference.tcfq.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.service.repay.TcfqRepayPlanService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * 甜橙分期退汇结果通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "channelcore.queue.remittanceBack", describe = "【消息】甜橙分期退汇结果通知")
public class TcfqRemittanceBackRabbitMqHandler extends AbsRabbitmqHandlerService<RemittanceBackRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private TcfqRepayPlanService tcfqRepayPlanService;

    @Override
    public void verifyParameter(RemittanceBackRabbitMqRequest request) throws BizException {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RemittanceBackRabbitMqRequest request) {
        String reqStr = JSON.toJSONString(request);
        logger.info("接收甜橙分期退汇结果消息 :{} ", reqStr);
        String channel = request.getChannel();
        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
        if (null == ua) {
            logger.info("甜橙分期借款成功推送额度变更授信成功记录不存在.uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getOrderNo());
        if (lendOrderExt == null) {
            logger.warn("OrderNo不存在 {}", request.getOrderNo());
            return RabbitMqProcessResponse.builder().build();
        }
        if (!LendOrderExtStatusEnum.SUCCESS.name().equals(lendOrderExt.getStatus())) {
            logger.warn("只有借款成功才能退汇");
            return RabbitMqProcessResponse.builder().build();
        }
        LendResultRabbitMqRequest lendResultreq = new LendResultRabbitMqRequest();
        lendResultreq.setUid(request.getUid());
        lendResultreq.setOrderNo(request.getOrderNo());
        lendResultreq.setLendStatus(LendStatusCode.lendFailed);
        lendResultreq.setFailedReason("人工发起退汇");
        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(lendResultreq);
        if (lendOrder == null) {
            logger.warn("退汇更新失败.");
            throw new ServiceException("退汇更新失败");
        }
        // 推送订单关闭状态
        tcfqRepayPlanService.convertLoanCloseNotify(lendOrder);
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
