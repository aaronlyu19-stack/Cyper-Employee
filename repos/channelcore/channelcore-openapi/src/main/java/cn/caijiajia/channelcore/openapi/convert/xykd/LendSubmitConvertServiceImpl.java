package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.Request;
import cn.hutool.core.util.StrUtil;

import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

/**
 * 放款提交转换服务
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service("xykdLendSubmitConvertServiceImpl")
public class LendSubmitConvertServiceImpl extends BaseConvertService implements IConvertService {
    @Override
    public String scene() {
        return RouteKey.LEND_SUBMIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendSubmitRequest lendSubReq = (LendSubmitRequest) requestBody;
        if (StrUtil.isAllNotEmpty(lendSubReq.getLendToken(),lendSubReq.getChannelEquityOrderNo())) {
            lendSubReq.setChooseEquityLend(Indicator.Y);
        }
        return lendSubReq;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) request;
        JSONPath.set(resp,"$.content.data.orderNo",lendSubmitRequest.getThirdOrderNo());
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}
