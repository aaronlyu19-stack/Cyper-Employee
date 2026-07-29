package cn.caijiajia.channelcore.openapi.convert.msxj;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.facade.Request;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.function.Function;


/**
 * 用户进件结果查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class MsxjQueryCreditConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.QUERY_CREDIT;
    }

    /**
     * 将给定的对象转换为请求对象。
     * 此方法重写了父类方法，以实现特定的转换逻辑。
     *
     * @param req         入参对象，该方法中未使用，保留以符合接口约定。
     * @param requestBody 一个包含请求数据的对象，将被直接转换为请求。
     * @return 返回RestFulRequestBody对象，即转换后的请求对象。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    /**
     * 根据配置响应对象和请求对象，转换为DTO V2版本的对象。
     * 主要用于处理信用额度响应的转换，包括计算和设置各种费用率、待还金额等相关信息。
     *
     * @param configRespVo 配置响应对象，包含信用额度响应信息。
     * @param resp         原始响应对象，需要根据配置响应信息进行转换和填充。
     * @param request      请求对象，用于辅助响应转换（本方法中未直接使用，但保留以备后续扩展）。
     * @return 转换后的DTO对象。
     */
    @Override
    public Object convertToDtoV2(ConfigRespVo configRespVo, Object resp, Request request) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) configRespVo.getResp();
        if(CollectionUtils.isNotEmpty(queryCreditResponse.getLoanRate())){
            Float annualFeeRate = queryCreditResponse.getLoanRate().stream()
                    .min(Comparator.comparing(Function.identity())).orElse((float) 0);
            //授信利率
            JSONPath.set(resp, "$.data.creditData.creditIntRate", BigDecimal.valueOf(annualFeeRate).setScale(4, RoundingMode.HALF_UP));
        }else{
            JSONPath.set(resp, "$.data.creditData.creditIntRate", BigDecimal.valueOf(0).setScale(4, RoundingMode.HALF_UP));
        }

        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }
}
