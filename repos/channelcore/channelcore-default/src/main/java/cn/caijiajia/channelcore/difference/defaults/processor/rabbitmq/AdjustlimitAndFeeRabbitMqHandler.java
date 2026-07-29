package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.enums.AdjustLimitChangeTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RabbitTriggerWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitMsg;
import cn.caijiajia.channelcore.entity.mqdto.AdjustPriceList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.pricing.common.req.UserPricingInfoReq;
import cn.caijiajia.pricing.common.resp.UserPricingInfoResp;
import cn.caijiajia.pricing.common.vo.UserPricingInfoBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RabbitMqHandler(routeKey = "channelcore.queue.adjustlimitAndFee", describe = "【消息】调额调价结果通知")
public class AdjustlimitAndFeeRabbitMqHandler extends AbsRabbitmqHandlerService<AdjustLimitMsg, RabbitMqProcessResponse> {
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Autowired
    private RabbitTriggerWrapMapper rabbitTriggerWrapMapper;
    @Autowired
    private PricingFeignClient pricingFeignClient;
    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private ICreditQueryService creditQueryService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserInfoHelper userInfoHelper;

    @Override
    public void verifyParameter(AdjustLimitMsg request) throws BizException {
        if (StringUtils.isNotBlank(request.getStatus()) && !"SUCCESS".equals(request.getStatus())) {
            logger.info("状态不正常 status:{} , 流程完结且成功", request.getStatus());
            throw new BizException("非法的状态,Status:" + request.getStatus());
        }
    }

    @Override
    public RabbitMqProcessResponse handle(AdjustLimitMsg request) throws ServiceException {
        logger.info("接收新调额调价结果消息:{}", JSONObject.toJSON(request));
        List<UserInfo> list = rabbitTriggerWrapMapper.findByUid(request.getUid());
        if (null == list || list.isEmpty()) {
            logger.info("非法的uid:{} 参数", request.getUid());
            throw new BizException("非法的参数,不存在的uid:" + request.getUid());
        }
        ;
        for (UserInfo userInfo : list) {
            // 校验用户状态
            final String uid = userInfo.getUid();
            UserVo userVo = userFeignClient.getUserInfo(uid);
            if (userInfoHelper.isUserCancelled(userVo)) {
                logger.info("uid:{}已注销,忽略额调价结果消息", uid);
                return RabbitMqProcessResponse.builder().build();
            }
            List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(uid);
            if (CollectionUtils.isNotEmpty(blockCodeBOList)) {
                logger.info("uid:{}被管制,忽略额调价结果消息", uid);
                return RabbitMqProcessResponse.builder().build();
            }

            //调额列表
            List<AdjustLimitList> adjustLimitList = request.getAdjustLimitList();
            if (CollectionUtils.isNotEmpty(adjustLimitList)) {
                //根据channel过滤调额账户
                List<AdjustLimitList> adjustLimitListChannel = adjustLimitList.stream().filter(adjustLimit -> adjustLimit.getBusinessType().equals("API_ASSET_" + userInfo.getChannel()) && (adjustLimit.getChangeType().contains("UP") || adjustLimit.getChangeType().contains("DOWN"))).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(adjustLimitListChannel)) {
                    AdjustLimitList adjustLimit = adjustLimitListChannel.get(0);
                    //调额场景下需要判断调额后可用额度是否为0
                    if(AdjustLimitChangeTypeEnum.CHANGE_LIMIT_UP.name().equals(adjustLimit.getChangeType()) && StringUtils.contains(adjustLimit.getAdjustReason(), Constants.QUOTA_ADJUST_REASON)){
                        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userInfo.getUid(), userInfo.getChannel());
                        if(Objects.nonNull(queryCreditResponse.getMaxAmount()) && queryCreditResponse.getMaxAmount() == 0){
                            logger.info("uid:{},channel: {}调额后可用额度为0,忽略额调价结果消息", uid,userInfo.getChannel());
                            updateUserApplyLimit(queryCreditResponse);
                            return RabbitMqProcessResponse.builder().build();
                        }
                    }
                    AvailableQuotaChangeRabbitMqRequest req = new AvailableQuotaChangeRabbitMqRequest();
                    req.setChannel(userInfo.getChannel());
                    req.setAdjustLimitList(adjustLimit);
                    req.setUid(userInfo.getUid());
                    channelcoreProductImpl.sendRouterEventExceedMsg(userInfo.getChannel(), "channelcore.queue.availableQuota.change", req);
                    logger.info("转发调额消息：{}", JSON.toJSON(req));
                }
            }
            //调价列表
            List<AdjustPriceList> adjustPriceList = request.getAdjustPriceList();
            if (CollectionUtils.isNotEmpty(adjustPriceList)) {
                //根据channel过滤调额账户
                List<AdjustPriceList> adjustPriceListListChannel = adjustPriceList.stream().filter(adjustPrice -> adjustPrice.getChannel().equals(userInfo.getChannel()) && (adjustPrice.getMsgType().contains("UP") || adjustPrice.getMsgType().contains("DOWN"))).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(adjustPriceListListChannel)) {
                    AvailableQuotaChangeRabbitMqRequest req = new AvailableQuotaChangeRabbitMqRequest();
                    AdjustPriceList adjustPriceList1 = adjustPriceListListChannel.get(0);
                    req.setChannel(userInfo.getChannel());
                    req.setAdjustPriceList(adjustPriceList1);
                    req.setUid(userInfo.getUid());
                    //针对调价，调用pricing系统的queryPricingInfo获取调价前的费率
                    UserPricingInfoResp userPricingInfoResp = pricingFeignClient.queryPricingInfo(UserPricingInfoReq.builder().uid(userInfo.getUid()).productCds(Lists.newArrayList(adjustPriceList1.getProductCd())).channel(userInfo.getChannel()).stageNo("12").build());
                    logger.info("获取历史定价接口返回：{}", JSON.toJSON(userPricingInfoResp));
                    if (userPricingInfoResp != null && CollectionUtils.isNotEmpty(userPricingInfoResp.getUserPricingInfos())) {
                        List<UserPricingInfoBo> userPricingInfos = userPricingInfoResp.getUserPricingInfos();
                        adjustPriceList1.setPostFeeValue(userPricingInfos.get(0).getPostFeeValue());
                        adjustPriceList1.setPreFeeValue(userPricingInfos.get(0).getPreFeeValue());
                    }
                    channelcoreProductImpl.sendRouterEventExceedMsg(userInfo.getChannel(), "channelcore.queue.availableQuota.change", req);
                    logger.info("转发调价消息：{}", JSON.toJSON(req));
                }
            }

        }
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

    private void updateUserApplyLimit(QueryCreditResponse queryCreditResponse){
        UserApply userApply = new UserApply();
        userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
        userApply.setCreditLimit(queryCreditResponse.getLimit());
        userApply.setAssetLimit(queryCreditResponse.getLimit());
        userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
    }

}
