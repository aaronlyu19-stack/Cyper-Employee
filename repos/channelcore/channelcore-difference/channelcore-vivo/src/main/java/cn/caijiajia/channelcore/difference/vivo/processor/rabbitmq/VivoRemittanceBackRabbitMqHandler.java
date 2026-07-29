package cn.caijiajia.channelcore.difference.vivo.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoLendResultPushNotifyBo;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoRequestBody;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@RabbitMqHandler(routeName = VivoSystemConstant.RouteName_Code, routeKey = "channelcore.queue.remittanceBack", describe = "【消息】VIVO退汇结果通知")
public class VivoRemittanceBackRabbitMqHandler extends AbsRabbitmqHandlerService<RemittanceBackRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private ILendQueryService lendQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private ICreditQueryService creditQueryServiceImpl;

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
        logger.info("接收VIVO退汇结果消息 :{} ", reqStr);
        String channel = request.getChannel();
        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
        if (null == ua) {
            logger.info("VIVO借款成功推送额度变更授信成功记录不存在.uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getOrderNo());
        if (lendOrderExt == null) {
            logger.warn("OrderNo不存在 {}", request.getOrderNo());
            return convertToDto(null);
        }
        if (!LendOrderExtStatusEnum.SUCCESS.name().equals(lendOrderExt.getStatus())) {
            logger.warn("只有借款成功才能退汇");
            return convertToDto(null);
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

        UserApply userApply = creditQueryServiceImpl.getUserApply(request.getUid(), channel);
        VivoRequestBody requestBody = VivoRequestBody.builder().build();

        VivoLendResultPushNotifyBo.VivoLendResultPushNotifyBoBuilder bo = VivoLendResultPushNotifyBo.builder();
        bo.openId(lendOrder.getCuid());
        bo.creditRefNo(userApply.getSerial());
        bo.transRefNo(lendOrder.getSerial());
        bo.partnerTransRefNo(lendOrder.getOrderNo());
        String status = "02";
        bo.status(status);
        bo.waitingDays(1);//等待天数
        bo.hasReturnRemittance(true);
        requestBody.setData(bo.build());
        VivoNotifOutDTO notifOut = commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", requestBody, VivoNotifOutDTO.class);
        if (notifOut.getBizContent() == null || !notifOut.getBizContent().equals("Y")) {
            throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
        }
        return convertToDto(null);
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
