package cn.caijiajia.channelcore.openapi.convert.ksqb.lend;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.facade.Request;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * 快手借款结果查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class KsqbLendQueryConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.LEND_QUERY;
    }

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    /**
     * 将请求对象转换为具体的请求格式。
     *
     * @param req 原始请求对象，需要进行转换和填充。
     * @param requestBody 提供额外请求数据的载体，用于提取特定的信息进行处理。
     * @return 转换后的请求对象，准备进行进一步的处理或发送。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 返回转换和填充后的请求对象
        return requestBody;
    }

    /**
     * 将后端响应转换为DTO (数据传输对象)。
     * 该方法会检查贷款状态，如果不为"LEND_SUCCESS"，则会将响应中的"rate_list"设置为null。
     *
     * @param responseBody 后端响应的正文体，预期为一个特定的响应体类型。
     * @param resp 原始响应对象，将在此对象基础上进行修改。
     * @param request 原始的请求对象，该方法中未使用，但可能在子类中被用到。
     * @return 修改后的响应对象，可用于进一步处理或直接返回给客户端。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendQueryResponse lendQueryResponse = (LendQueryResponse) responseBody;
        // 检查贷款状态是否不为"LEND_SUCCESS"，若是，则移除"rate_list"
        if(!LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendQueryResponse.getLoanStatus())){
            // 移除"rate_list"字段
            JSONPath.remove(resp, "$.data.rate_list");
        }
        // 返回修改后的响应对象
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
}
