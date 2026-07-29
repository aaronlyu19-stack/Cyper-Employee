package cn.caijiajia.channelcore.difference.didi.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.entity.mqdto.DidiLendResultNotifyBo;
import cn.caijiajia.channelcore.difference.didi.entity.mqdto.DidiNotiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendQueryResponse;
import cn.caijiajia.channelcore.difference.didi.enums.RespDidiSysCode;
import cn.caijiajia.channelcore.difference.didi.service.DidiLendInfoService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@RabbitMqHandler(routeName = DidiSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class DidiLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse>{
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private DidiLendInfoService didiLendInfoService;

    @Override
    public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) throws ServiceException {
        logger.info("DDJR接收借款结果消息 : {}" , JSON.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
        if (null == ua) {
            logger.info("Didi借款成功推送额度变更授信成功记录不存在.uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }
        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return RabbitMqProcessResponse.builder().build();
        }

        UserInfo userInfo=userInfoWrapMapper.queryByCuid(lendOrder.getCuid());
        if(userInfo==null){
            logger.warn("API用户未有注册信息");
            return RabbitMqProcessResponse.builder().build();
        }
        //将cuid放入threadLocal方便加密层取值
        HttpReqContextLocal.get().getArguments().put("cuid", lendOrder.getCuid());
        DidiLendResultNotifyBo requestBody = DidiLendResultNotifyBo.builder().build();
        if (request.getLendStatus() == LendStatusCode.lent
                || request.getLendStatus() == LendStatusCode.rejected
                || request.getLendStatus() == LendStatusCode.lendFailed) {
            HttpReqContextLocal.getArgs().put("serviceDataOrder",lendOrder);
            DidiLendQueryResponse didiLendQueryResponse=didiLendInfoService.getLendInfo();

            BeanUtils.copyProperties(didiLendQueryResponse,requestBody);
        }  else {
            logger.info("状态非法 {} {}" , request.getLendStatus() , request.getOrderNo());
            return RabbitMqProcessResponse.builder().build();
        }
        //推送借款结果
        DidiNotiOutDTO notifOut = commonService.egressPost(channel, "lendResultNotify",
                requestBody, DidiNotiOutDTO.class);
        if (notifOut == null || notifOut.getErrorCode().equals(RespDidiSysCode.ERROR.getCode()) ) {
            throw new ServiceException(new RuntimeException(StringUtils
                    .defaultString((null == notifOut)?"DDJR回调联通借款结果异常":notifOut.getErrorMsg())));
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
