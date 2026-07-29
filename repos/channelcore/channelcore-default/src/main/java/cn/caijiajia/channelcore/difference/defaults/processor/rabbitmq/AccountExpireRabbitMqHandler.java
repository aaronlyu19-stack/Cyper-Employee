package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.credit.IAccountExpireNotifyService;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * 重资产账户有效期过期
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = "default", routeKey = "channelcore.exchange.accountExpire", describe = "【消息】重资产账户有效期过期")
public class AccountExpireRabbitMqHandler extends AbsRabbitmqHandlerService<AccountExpireRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private IUserService userService;
    @Autowired
    private RestFulServiceContext restFulServiceContext;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public void verifyParameter(AccountExpireRabbitMqRequest request) throws BizException {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(AccountExpireRabbitMqRequest request) throws ServiceException {
        logger.info("接收重资产账户有效期过期消息:{}", JSON.toJSON(request));
        final Date expireDate = request.getExpireDate();
        // 校验本地账户额度有效期
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        if (applyLocalData == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            return RabbitMqProcessResponse.builder().build();
        }
        // 更新本地额度
        UserApply userApply = new UserApply();
        userApply.setId(applyLocalData.getId());
        userApply.setAssetAccountExpireDate(expireDate);
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
        HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, request.getChannel());
        // 回调第三方
        final BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(request.getChannel(), RestFulServices.ACCOUNT_EXPIRE.getServiceId());
        if (baseRestFulService != null) {
            IAccountExpireNotifyService accountExpireNotifyService = (IAccountExpireNotifyService) baseRestFulService;
            accountExpireNotifyService.notify(request);
        }
        return RabbitMqProcessResponse.builder().build();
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
