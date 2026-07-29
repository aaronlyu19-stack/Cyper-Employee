package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrLimitUseErrStatus;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;


/**
 * 用户进件结果查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class HtjrCreditLimitConvertServiceImpl implements IConvertService {

    @Resource
    private ICreditQueryService creditQueryService;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private ILendBasicService lendBasicService;

    @Override
    public String scene() {
        return RouteKey.CREDIT_LIMIT;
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
        CreditLimitRequest creditLimitRequest = (CreditLimitRequest) requestBody;
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(creditLimitRequest.getUserId(), channel());
        creditLimitRequest.setApplyNo(ua.getSerial());
        return requestBody;
    }

    /**
     * 将业务对象转换为DTO（数据传输对象）的工具方法。
     * 主要用于将信用限制的响应数据格式化为前端需要的格式。
     *
     * @param responseBody 原始的响应体对象，类型为DefaultResponseBody。
     * @param resp 响应数据，待格式化的对象。
     * @param request 请求对象，用于获取用户信息。
     * @return 格式化后的响应数据。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditLimitRequest creditLimitRequest = (CreditLimitRequest) request;
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(creditLimitRequest.getUserId(), channel());
        QueryCreditResponse queryCreditResponse=creditQueryService.creditQuery(ua.getUid(),channel());
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) responseBody;
        // 从费用率信息列表中提取最小的年费率
        Float annualFeeRate = creditLimitResponse.getFeeRateInfoList().stream()
                .map(CreditLimitResponse.FeeRateResp::getAnnualFeeRate)
                .min(Comparator.comparing(Function.identity())).orElse(null);
        // 如果找到了年费率，则将其设置到响应对象的指定路径
        if (Objects.nonNull(annualFeeRate)) {
            //授信利率
            annualFeeRate = annualFeeRate * 100;
            JSONPath.set(resp, "$.data.productInfo.annualRate", BigDecimal.valueOf(annualFeeRate).setScale(4, RoundingMode.HALF_UP));
        }

        if (Objects.nonNull(queryCreditResponse) && CollectionUtils.isNotEmpty(queryCreditResponse.getLoanDayRate())) {
            Float dayRate = queryCreditResponse.getLoanDayRate().get(0);
            dayRate = dayRate * 100;
            JSONPath.set(resp, "$.data.productInfo.dayRate", BigDecimal.valueOf(dayRate).setScale(4, RoundingMode.HALF_UP));
        }

        //查询借款处理中的订单
        List<LendOrder> processingOrder = lendBasicService.findProcessingOrder(ua.getUid(), ua.getChannel());
        if(CollectionUtils.isNotEmpty(processingOrder)){
            JSONPath.set(resp, "$.data.limitUseErrStatus", HtjrLimitUseErrStatus.APPLYING_ERR.name());
        }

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
