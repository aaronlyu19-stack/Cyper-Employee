package cn.caijiajia.channelcore.openapi.handle.xykd;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdRepayCardCheckRequest;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdRepayCardCheckResponse;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;

import javax.annotation.Resource;
import java.util.Objects;

import static cn.caijiajia.channelcore.service.consts.CommonConsts.PAYMENT_BIND_CARD;

/**
 * 还款支付前签约校验
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "xykdRepayCardCheck", describe = "【接口】还款支付前签约校验")
public class XykdRepayCardCheckHandler extends AbsRestFulHandlerService<XykdRepayCardCheckRequest, XykdRepayCardCheckResponse> {

    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Resource
    private ICardBasicService cardBasicService;

    private static final String REPAY_CHANGE = "repayChange";
    private static final String REPAY_CONFIRM = "repayConfirm";

    /**
     * 校验
     *
     * @param xykdRepayCardCheckRequest 请求
     * @throws BizException 异常
     */
    @Override
    public void verifyParameter(XykdRepayCardCheckRequest xykdRepayCardCheckRequest) throws BizException {

    }

    /**
     * 处理银行卡检查请求
     * 该方法根据请求判断是否需要签约，并返回结果
     *
     * @param xykdRepayCardCheckRequest 银行卡检查请求对象，包含用户ID、银行卡ID、场景等信息
     * @return XykdRepayCardCheckResponse 银行卡检查响应对象，包含是否需要代偿的信息
     * @throws ServiceException 如果绑卡信息不存在或订单不存在时抛出服务异常
     */
    @Override
    public XykdRepayCardCheckResponse handle(XykdRepayCardCheckRequest xykdRepayCardCheckRequest) throws ServiceException {
        // 获取请求渠道信息
        String channel = ParameterThreadLocal.getRequestChannel();

        // 根据用户ID、渠道、银行卡ID、绑定状态查询绑卡信息
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(xykdRepayCardCheckRequest.getXyUserId(),
                channel, xykdRepayCardCheckRequest.getBankCardId(), PAYMENT_BIND_CARD, CardSignStatusEnum.Y.name());

        // 检查绑卡信息是否存在，如果不存在抛出异常
        PreconditionUtil.checkArgument(null != bindCard, () -> new ParamCheckException("bankCardId非法"));

        // 根据订单序列号和渠道查询订单扩展信息
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(xykdRepayCardCheckRequest.getLoanOrderId(), channel);
        // 检查订单扩展信息是否存在，如果不存在抛出异常
        PreconditionUtil.checkArgument(null != lendOrderExt, () -> new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST));

        // 初始化是否需要签约
        boolean needAdvance = false;

        // 根据用户ID、渠道、银行卡ID、银行信息和绑定状态查询绑卡信息
        BindCard asseBankCard = cardBasicService.queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(xykdRepayCardCheckRequest.getXyUserId(),
                channel, xykdRepayCardCheckRequest.getBankCardId(), lendOrderExt.getBank(), CardSignStatusEnum.Y.name());

        // 如果未找到绑卡信息，设置需要签约
        if (Objects.isNull(asseBankCard)) {
            needAdvance = true;
        }

        // 创建并返回银行卡检查响应对象
        XykdRepayCardCheckResponse xykdRepayCardCheckResponse = new XykdRepayCardCheckResponse();
        xykdRepayCardCheckResponse.setNeedAdvance(needAdvance);
        return xykdRepayCardCheckResponse;
    }

    /**
     * 请求转换
     *
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     *
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}