package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmLendStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmLoanAuditStatus;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRemittanceBackNotify;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmCallBackService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@RabbitMqHandler(routeName = SystemConstant.DXM_ROUTENAME, routeKey = "channelcore.queue.remittanceBack", describe = "【消息】DXM退汇结果通知")
public class DxmRemittanceBackRabbitMqHandler extends AbsRabbitmqHandlerService<RemittanceBackRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private DxmCallBackService dxmCallBackService;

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
        logger.info("接收DXM退汇消息 :{} ", reqStr);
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

        //通知渠道
        DxmRequest notifyReq = DxmRequest.builder()
                .data(DxmRequest.RequestData.builder()
                        .reqSn(UuidUtil.uuid())
                        .timestamp(String.valueOf(System.currentTimeMillis()))
                        .bizMsg(buildRemittanceBackNotify(lendOrder,lendOrderExt))
                        .build())
                .bizType("loanResultNotify").build();
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.DXM_ROUTENAME);
        dxmCallBackService.notifyNoConvert(notifyReq, "loanResultNotify",
                channelConfig.getLendConfig().getLendResultNotify(), channelConfig.getChannelBaseConfig().getEgressAlias());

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

    private DxmRemittanceBackNotify buildRemittanceBackNotify(LendOrder lendOrder,LendOrderExt lendOrderExt){
        return DxmRemittanceBackNotify.builder()
                .loanOrderId(lendOrder.getSerial())
                .customerId(Long.valueOf(lendOrder.getCuid()))
                .sessionId((String) JSONPath.read(lendOrderExt.getExtInfo(), "$.sessionId"))
                .loanAuditStatus(DxmLoanAuditStatus.AUDITED.getCode())
                .paymentStatus(DxmLendStatus.CANCEL.getCode())
                .build();
    }

}
