package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.handle.item.LendCheckFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.entity.xykd.LendCheckData;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendCheckFieldHandleServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 小赢卡贷动前查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service("xykdLendCheckConvertServiceImpl")
public class LendCheckConvertServiceImpl extends BaseConvertService implements IConvertService {

    @Autowired
    @Qualifier("xykdLendCheckFieldHandleServiceImpl")
    private LendCheckFieldHandleServiceImpl lendCheckFieldHandleService;

    @Override
    public String scene() {
        return RouteKey.LEND_CHECK;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendCheckRequest lendCheckRequest = (LendCheckRequest) request;
        LendCheckResponse lendCheckResponse = (LendCheckResponse) responseBody;
        LendCheckFieldHandleVo handleVo = new LendCheckFieldHandleVo();
        handleVo.setUserId(lendCheckRequest.getCuid());
        handleVo.setCanLoan(lendCheckResponse.getCanLoan());
        handleVo.setReason(lendCheckResponse.getReason());
        handleVo.setBankCardId(lendCheckRequest.getBankCardId());

        final LendCheckData lendCheckData = LendCheckData.builder()
                .result(lendCheckFieldHandleService.resultConvert(handleVo))
                .refuseMsg(lendCheckFieldHandleService.refuseMsgConvert(handleVo))
                .verifyList(lendCheckFieldHandleService.verifyListConvert(handleVo))
                .build();

        return super.success(lendCheckData);
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}
