package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongLendResultNotifyBo;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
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

@RabbitMqHandler(routeName = BairongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.remittanceBack", describe = "【消息】百融退汇结果通知")
public class BairongRemittanceBackRabbitMqHandler extends AbsRabbitmqHandlerService<RemittanceBackRabbitMqRequest, RabbitMqProcessResponse> {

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
        logger.info("接收百融退汇结果消息 :{} ", reqStr);
        String channel = request.getChannel();
        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
        if (null == ua) {
            logger.info("百融借款成功推送额度变更授信成功记录不存在.uid:{}", request.getUid());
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
        BairongLendResultNotifyBo requestBody = BairongLendResultNotifyBo.builder()
                .loanId(Integer.parseInt(lendOrder.getSerial()))
                //退汇状态是7009
                .status(7009)
                .remark(lendOrder.getMessage())
                .build();

        //推送退汇结果
        BairongNotifOutDTO notifOut = commonService.egressPost(channel, "lendResultNotify", requestBody, BairongNotifOutDTO.class);
        if (notifOut == null || notifOut.getCode() != 0) {
            if (notifOut != null && notifOut.getCode() == 50003) {
                logger.info("回调联通结果消息 {}", notifOut.getMessage());
            } else {
                throw new ServiceException(new RuntimeException((notifOut == null) ? "回调异常"
                        : notifOut.getMessage()));
            }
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
