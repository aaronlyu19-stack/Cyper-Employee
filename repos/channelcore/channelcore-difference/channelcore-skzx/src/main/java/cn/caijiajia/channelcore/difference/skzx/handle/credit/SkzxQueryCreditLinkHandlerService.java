package cn.caijiajia.channelcore.difference.skzx.handle.credit;

import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditLinkRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditLinkResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 360数科智信查询授信链接
 *
 * @author wangtaotao
 */
@RestFulHandler(name = "skzxQueryCreditLink", describe = "【接口】查询授信链接")
public class SkzxQueryCreditLinkHandlerService extends AbsRestFulHandlerService<SkzxQueryCreditLinkRequest, SkzxQueryCreditLinkResponse> {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(SkzxQueryCreditLinkRequest request) throws BizException {
    }

    @Override
    public SkzxQueryCreditLinkResponse handle(SkzxQueryCreditLinkRequest queryCreditLinkRequest) throws ServiceException {
        JSONObject channelParam = configsUtil.getChannelParam(SystemChannel.SKZX.getChannel());
        if (channelParam != null && channelParam.containsKey(SkzxConstants.CREDIT_LINK)) {
            String creditLink = channelParam.getString(SkzxConstants.CREDIT_LINK);
            creditLink = String.format(creditLink, queryCreditLinkRequest.getUserId(), queryCreditLinkRequest.getCreditApplyNo(), queryCreditLinkRequest.getProductCode());
            return SkzxQueryCreditLinkResponse.builder()
                    .status(CommonResult.S.name())
                    .link(creditLink)
                    .build();
        }
        return SkzxQueryCreditLinkResponse.builder()
                .status(CommonResult.F.name())
                .build();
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
