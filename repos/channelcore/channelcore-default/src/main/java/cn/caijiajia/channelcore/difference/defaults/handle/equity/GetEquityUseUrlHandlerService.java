package cn.caijiajia.channelcore.difference.defaults.handle.equity;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.webvo.defaults.EquityUserUrlQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.EquityUserUrlQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

/**
 * @author by LZB
 * @Classname GetEquityUseUrlHandlerService
 * @Description 获取行权url
 * @Date 2020/7/14 14:22
 */
@RestFulHandler(name = "getEquityUserUrl", describe = "【接口】获取行权url")
public class GetEquityUseUrlHandlerService extends AbsRestFulHandlerService<EquityUserUrlQueryRequest, EquityUserUrlQueryResponse> {
    private static final String CONTEXT_LENDORDER = "serviceDataOrder";
    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private EquityServiceProxy equityServiceProxy;

    @Override
    public void verifyParameter(EquityUserUrlQueryRequest request) {
        PreconditionUtil.checkArgument(!StringUtils.isAllBlank(request.getChannelEquityOrderNo(), request.getChannelOrderNo()), () -> new ServiceException("订单号和权益订单号不能都为空"));
        LendOrderExt lendOrderExt = null;
        if (StringUtils.isNotBlank(request.getChannelEquityOrderNo())) {
            lendOrderExt = lendBasicService.queryExtByChannelEquityOrderNoAndChannel(request.getChannelEquityOrderNo(), HttpReqContextLocal.getChannel());

        } else {
            lendOrderExt = lendBasicService.queryExtBySerialAndChannel(request.getChannelOrderNo(), HttpReqContextLocal.getChannel());

        }
        if (lendOrderExt == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().refreshArgument(CONTEXT_LENDORDER, lendOrderExt);
    }

    @Override
    public EquityUserUrlQueryResponse handle(EquityUserUrlQueryRequest request) {
        // 从本地上下文中获取借贷订单对象
        LendOrderExt lendOrderExt = (LendOrderExt) HttpReqContextLocal.getArgs().get(CONTEXT_LENDORDER);
        EquityUserUrlInfoBO equityUserUrlInfoBO = equityServiceProxy.getEquityUserUrlInfoBO(lendOrderExt);
        return JSON.parseObject(JSON.toJSONString(equityUserUrlInfoBO), EquityUserUrlQueryResponse.class);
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
