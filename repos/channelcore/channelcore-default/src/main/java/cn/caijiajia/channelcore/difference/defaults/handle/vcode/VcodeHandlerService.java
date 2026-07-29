package cn.caijiajia.channelcore.difference.defaults.handle.vcode;

import cn.caijiajia.channelcore.entity.webvo.defaults.VcodeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.VcodeResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;

/**
 * @author by LZB
 * @Classname VcodeHandlerService
 * @Description 验证码发送处理类
 * @Date 2020/7/24 9:57
 */
@RestFulHandler(name = "sendCode", describe = "【接口】验证码发送服务")
public class VcodeHandlerService extends AbsRestFulHandlerService<VcodeRequest, VcodeResponse> {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private IVcodeService vcodeService;

    @Override
    public void verifyParameter(VcodeRequest request) throws BizException {

    }

    @Override
    public VcodeResponse handle(VcodeRequest request) throws ServiceException {
        VcodeTemplateEnum vcodeTemplate;
        try {
            vcodeTemplate = VcodeTemplateEnum.valueOf(request.getType());
        } catch (Exception e) {
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_TEMPLATE_ERROR.getCode(), ChannelBusinessErrorEnum.VCODE_TEMPLATE_ERROR.getMsg());
        }
        String seqNo = null;
        try {
            seqNo = vcodeService.sendCode(request.getMobileNo(), vcodeTemplate, request.getType());
        } catch (Exception e) {
            logger.error("发送验证码出错{}", e.getMessage(), e);
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_ERROR.getCode(), ChannelBusinessErrorEnum.VCODE_SEND_ERROR.getMsg());
        }
        VcodeResponse vcodeQueryResponse =new VcodeResponse();
        vcodeQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        vcodeQueryResponse.setSeqNo(seqNo);

        return vcodeQueryResponse;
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
