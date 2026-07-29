package cn.caijiajia.channelcore.openapi.mq.hello;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.handle.credit.QueryCreditV2HandlerService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.CreditAccountStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.entity.hello.HelloAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.Objects;

import static cn.caijiajia.channelcore.config.constants.RouteKey.AVAILABLE_QUOTA_CHANGE_NOTIFY;
import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * 调额通知
 *
 */
@RabbitMqHandler(routeName = SystemConstant.HELLO_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】HELLO调额通知")
public class HelloQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ConfigNotifyService configNotifyService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private QueryCreditV2HandlerService queryCreditV2HandlerService;

    /**
     * 校验传入的请求参数是否有效。
     *
     * @param request 包含用户ID等信息的RabbitMQ请求对象，类型为LendResultRabbitMqRequest。
     * @throws BizException 如果用户信息不存在，则抛出业务异常。
     */
    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request) throws BizException {
    }

    /**
     * 处理调额消息的接口。通过接收调额请求，查询用户授信状态及信息，
     * 更新用户授信额度及到期日，并根据不同的调整类型发送相应的通知。
     *
     * @param request 调额请求信息，包含用户ID、渠道信息等。
     * @return 处理结果的响应信息。
     * @throws ServiceException 如果处理过程中出现异常。
     */
    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request) throws ServiceException {
        // 记录调额消息日志
        logger.info("{} 调额消息:{}", request.getChannel(), JSONObject.toJSON(request));

        // 根据用户ID和渠道查询本地用户申请信息
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());

        // 查询用户授信信息
        QueryCreditRequest queryCreditRequest = new QueryCreditRequest();
        queryCreditRequest.setUserId(applyLocalData.getCuid());
        queryCreditRequest.setApplyNo(applyLocalData.getSerial());

        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument(HANDLER_REQUESTROUTENAME, applyLocalData.getChannel());

        QueryCreditResponse queryCreditResponse = queryCreditV2HandlerService.handle(queryCreditRequest);

        // 校验授信状态是否为审核通过，否则抛出异常
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", queryCreditResponse.getApplyNo());
            throw new BizException("非法的状态!");
        }


        // 初始化用户申请信息对象，用于更新数据库
        UserApply userApply = new UserApply();
        userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
        // 如果查询到的授信额度与本地数据不一致，则更新额度和资产额度
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
        }
        // 更新资产账户过期日期
        userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
        // 通过主键更新用户申请信息
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
        String interestAfterModify = BigDecimal.valueOf(queryCreditResponse.getMinLoanRate())
                .multiply(BigDecimal.valueOf(1000000))
                .setScale(0, RoundingMode.HALF_DOWN).toString();
        HelloAvailableQuotaChangeNotify helloAvailableQuotaChangeNotify = new HelloAvailableQuotaChangeNotify()
                .setCreditApplyId(applyLocalData.getSerial())
                .setAmountBeforeModify(applyLocalData.getCreditLimit())
                .setAmountAfterModify(queryCreditResponse.getLimit())
                .setInterestAfterModify(interestAfterModify)
                .setRateCode(String.valueOf(3))
                .setDeadlineAfterModify(Objects.nonNull(queryCreditResponse.getExpiryTime())?DateUtil.convert2Str(queryCreditResponse.getExpiryTime(),DateUtil.STANDARD_DATE_TIME_FORMAT):null)
                .setModifyDate(DateUtil.convert2Str(new Date(),DateUtil.STANDARD_DATE_TIME_FORMAT))
                .setStatus(convertStatus(queryCreditResponse.getCreditAccountStatus()));

        if(Objects.nonNull(request.getAdjustPriceList()) && Objects.nonNull(request.getAdjustPriceList().getPreFeeValue())){
            helloAvailableQuotaChangeNotify.setInterestBeforeModify(BigDecimal.valueOf(request.getAdjustPriceList().getPreFeeValue())
                    .multiply(BigDecimal.valueOf(1000000))
                    .setScale(0,RoundingMode.HALF_DOWN).toString());
        }else{
            helloAvailableQuotaChangeNotify.setInterestBeforeModify(interestAfterModify);
        }

        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(request.getChannel());
        // 解析渠道配置中的调额通知和渠道别名
        String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 发送调价通知
        configNotifyService.egressPost(request.getChannel(), egressAlias, AVAILABLE_QUOTA_CHANGE_NOTIFY, availableQuotaChangeNotify,
                JSON.toJSONString(helloAvailableQuotaChangeNotify), Maps.newHashMap(), null, true);

        // 返回处理结果响应
        return RabbitMqProcessResponse.builder().build();
    }

    private Integer convertStatus(String creditAccountStatus) {
        CreditAccountStatusEnum creditAccountStatusEnum = CreditAccountStatusEnum.valueOf(creditAccountStatus);
        switch (creditAccountStatusEnum){
            case EXPIRE:
                return 2;
            case BLOCKED:
                return 1;
            case ACCEPTED:
            case EXCEED:
                return 0;
            default:
                return 3;
        }
    }

    /**
     * 将请求转换为待处理的RabbitMQ响应对象。
     * <p>
     * 此方法目前仅用于构建一个空的RabbitMQ处理响应对象。具体的响应构建逻辑可能根据实际业务需求进行扩展。
     *
     * @param request 来自客户端的请求对象，当前未使用，但保留以备将来可能的使用。
     * @return 返回一个空的RabbitMQ处理响应对象。
     */
    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    /**
     * 将给定的值转换为RabbitMqProcessResponse对象。
     * 此方法目前实现在不使用传入值的情况下创建一个空的RabbitMqProcessResponse对象。
     *
     * @param value 传入的值，当前实现中未使用。
     * @return 返回一个新的、空的RabbitMqProcessResponse对象。
     */
    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
