package cn.caijiajia.channelcore.openapi.mq.htjr;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AdjustPriceList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.constant.htjr.LimitType;
import cn.caijiajia.channelcore.openapi.constant.htjr.LimitUpdateType;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 调额通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.HTJR_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】oppo调额通知")
public class HtjrQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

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
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        // 记录调额消息日志
        logger.info("{} 调额消息:{}", request.getChannel(), JSONObject.toJSON(request));

        // 查询用户授信信息
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid(), request.getChannel());

        // 校验授信状态是否为审核通过，否则抛出异常
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", queryCreditResponse.getApplyNo());
            throw new BizException("非法的状态!");
        }

        // 根据用户ID和渠道查询本地用户申请信息
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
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

        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(request.getChannel());
        // 解析渠道配置中的调额通知和渠道别名
        String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 构建调额通知信息对象
        HtjrAvailableQuotaChangeNotify htjrAvailableQuotaChangeNotify = new HtjrAvailableQuotaChangeNotify();
        htjrAvailableQuotaChangeNotify.setUserId(applyLocalData.getCuid());
        htjrAvailableQuotaChangeNotify.setLimitType(LimitType.CIRCLE.name());
        htjrAvailableQuotaChangeNotify.setCreditLimitBefore(applyLocalData.getCreditLimit());
        htjrAvailableQuotaChangeNotify.setCreditLimitNow(queryCreditResponse.getLimit());
        htjrAvailableQuotaChangeNotify.setRemainLimit(queryCreditResponse.getMaxAmount());
        htjrAvailableQuotaChangeNotify.setLimitExpireDate(queryCreditResponse.getExpiryTime());
        List<String> limitUpdateTypeList = new ArrayList<>();
        htjrAvailableQuotaChangeNotify.setLimitUpdateTypeList(limitUpdateTypeList);
        AdjustLimitList adjustLimitList = request.getAdjustLimitList();
        // 如果有调整额度的列表信息，则设置通知类型为调额，并构建调额变化信息
        if (Objects.nonNull(adjustLimitList)) {
            limitUpdateTypeList.add(LimitUpdateType.L.name());
        }
        htjrAvailableQuotaChangeNotify.setAnnualRateBefore(queryCreditResponse.getLoanRate().get(0).toString());
        htjrAvailableQuotaChangeNotify.setAnnualRateNow(queryCreditResponse.getLoanRate().get(0).toString());
        AdjustPriceList adjustPriceList = request.getAdjustPriceList();
        // 如果有调整价格的列表信息，则设置通知类型为调价，并构建调价变化信息
        if (Objects.nonNull(adjustPriceList)) {
            limitUpdateTypeList.add(LimitUpdateType.R.name());
            htjrAvailableQuotaChangeNotify.setAnnualRateBefore(adjustPriceList.getPreFeeValue().toString());
            htjrAvailableQuotaChangeNotify.setAnnualRateNow(adjustPriceList.getPostFeeValue().toString());
        }
        // 发送调价通知
        configNotifyService.egressPost(request.getChannel(), egressAlias, "accountChangeNotify", availableQuotaChangeNotify,
                JSON.toJSONString(htjrAvailableQuotaChangeNotify), Maps.newHashMap(), null, true);
        // 返回处理结果响应
        return RabbitMqProcessResponse.builder().build();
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
