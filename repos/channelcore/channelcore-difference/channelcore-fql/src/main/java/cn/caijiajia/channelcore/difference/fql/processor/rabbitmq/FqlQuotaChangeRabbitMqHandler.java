package cn.caijiajia.channelcore.difference.fql.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.fql.constants.FqlConstants;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.difference.fql.service.credit.FqlQuotaCallBackService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * 调额通知-风险触发
 *
 * 乐信不需要调价推送
 */
@RabbitMqHandler(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】调额通知")
public class FqlQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private FqlQuotaCallBackService fqlQuotaCallBackService;
    @Resource
    private ICreditQueryService creditQueryService;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request)
            throws BizException {
    }

    @Override
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        logger.info("分期乐调额消息:{}", JSONObject.toJSON(request));
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        String lawId = applyLocalData.getLawid();
        String openId = applyLocalData.getCuid();
        // 更新额度有效期
        QueryCreditResponse queryCredit = creditQueryService.creditQuery(request.getUid(),request.getChannel());
        UserApply userApply1 = new UserApply();
        userApply1.setId(applyLocalData.getId());
        userApply1.setAssetAccountExpireDate(queryCredit.getExpiryTime());
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply1);
        //查询授信信息
        FqlQueryCreditResponse queryCreditResponse = fqlQuotaCallBackService.getCreditQuota(openId, lawId);
        AdjustLimitList adjustLimit = request.getAdjustLimitList();
        if (adjustLimit != null) {
            if (applyLocalData.getCreditLimit() == null || queryCreditResponse.getCreditQuota() == null) {
                logger.info("三方进件号 lawId:{} 调额数据为空，非法!忽略", lawId);
                throw new BizException("非法的数据!");
            }
            // 更新本地额度
            if (!queryCreditResponse.getCreditQuota().equals(applyLocalData.getCreditLimit().toString())) {
                UserApply userApply = new UserApply();
                userApply.setId(applyLocalData.getId());
                userApply.setCreditLimit(queryCreditResponse.getCreditQuotaBranch());
                userApply.setAssetLimit(queryCreditResponse.getCreditQuotaBranch());
                userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
                logger.info("lawId = {}, 更新本地额度 = {}", lawId, queryCreditResponse.getCreditQuota());
            }
        }

        // 推送渠道
        fqlQuotaCallBackService.push(queryCreditResponse, openId, FqlConstants.RISK_AVAILABLE_QUOTA_CHANGE);
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
