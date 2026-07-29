package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbLoanApplyState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRespCode;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbLendSubmitResponse;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbResponse;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * 快手借款提交转换
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class HtjrLendSubmitConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.LEND_SUBMIT;
    }

    /**
     * 将请求对象转换为具体的请求格式。
     *
     * @param req 原始请求对象，需要进行转换和填充。
     * @param requestBody 提供额外请求数据的载体，用于提取特定的信息进行处理。
     * @return 转换后的请求对象，准备进行进一步的处理或发送。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 将请求体强转为LendSubmitRequest类型，以便提取特定字段
        // 返回转换和填充后的请求对象
        return requestBody;
    }

    /**
     * 将响应数据转换为DTO（数据传输对象）。
     * 此方法用于处理特定类型的响应转换，其中涉及到将第三方订单号赋值给响应数据的特定字段。
     *
     * @param responseBody 表示服务端返回的响应体，可能包含数据、状态码等信息。
     * @param resp 表示需要转换为DTO的原始响应对象。
     * @param request 表示客户端的请求对象，这里用于提取第三方订单号。
     * @return 返回转换后的响应对象，已根据需求进行了数据的赋值操作。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) request;
        JSONPath.set(resp, "$.data.outOrderNo",lendSubmitRequest.getThirdOrderNo());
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
