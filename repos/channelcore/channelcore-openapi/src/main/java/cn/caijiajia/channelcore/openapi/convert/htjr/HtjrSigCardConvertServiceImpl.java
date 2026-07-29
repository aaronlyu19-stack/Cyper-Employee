package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.facade.Request;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * 绑卡验签
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class HtjrSigCardConvertServiceImpl implements IConvertService {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String scene() {
        return RouteKey.SIGNING_CARD;
    }


    /**
     * 将内部请求对象转换为对外的请求对象。
     * 此方法主要用于在请求绑定银行卡操作前，通过银行卡号查询银行相关信息，并更新请求对象中的银行信息字段。
     *
     * @param req                  内部请求对象，不直接使用，用于实现接口规范。
     * @param requestBody          绑定银行卡的请求体，包含用户提交的银行卡信息。
     * @return RestFulRequestBody 经过转换后的请求体，包含了从银行卡号查询到的银行信息。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 将接口参数类型转换为具体的绑定银行卡请求类型
        SigningCardRequest signingCardRequest = (SigningCardRequest) requestBody;

        BindCard bindCard = bindCardWrapMapper.getCardBySerial(SystemConstant.HTJR_ROUTENAME,signingCardRequest.getUserId(), signingCardRequest.getCardId());
        if(Objects.nonNull(bindCard)){
            signingCardRequest.setCardNo(bindCard.getBankCardNo());
        }

        // 返回更新后的请求对象
        return signingCardRequest;
    }


    /**
     * 将业务对象转换为DTO（数据传输对象），用于绑定银行卡接口的响应数据处理。
     * 该方法主要负责根据请求中的用户ID和银行卡信息，查询已绑定的银行卡详情，并将银行卡ID和银行名称回填到响应数据中。
     *
     * @param responseBody 接口的响应体，用于存放返回的数据。
     * @param resp 原始的响应对象，需要在这个对象中填充银行卡信息。
     * @param request 接口的请求对象，包含用户ID和银行卡信息等。
     * @return 返回处理后的响应对象。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        // 将请求对象转换为SigningCardRequest类型，以便获取用户ID和银行卡信息
        SigningCardRequest signingCardRequest = (SigningCardRequest) request;
        // 根据用户ID、渠道名、银行卡号和资产银行代码，查询已绑定的银行卡信息
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(signingCardRequest.getUserId(), SystemConstant.HTJR_ROUTENAME, signingCardRequest.getCardNo());
        JSONPath.set(resp, "$.data.bankCardId", bindCard.getSerial());
        // 返回处理后的响应对象
        return resp;
    }


    /**
     * 获取渠道名称
     *
     * @return String 返回渠道名称
     */
    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
    }
}
