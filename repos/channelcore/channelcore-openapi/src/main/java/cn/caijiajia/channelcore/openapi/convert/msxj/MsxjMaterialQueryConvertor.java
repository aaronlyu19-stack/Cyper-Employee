package cn.caijiajia.channelcore.openapi.convert.msxj;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjMaterialQueryRequest;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 资料状态查询
 * @author wuxiaoxing
 * @date 2024/6/4 16:29
 */
public class MsxjMaterialQueryConvertor extends CommonConvertor {

    @Autowired
    private ParamHandleService paramHandleService;

    @Override
    public String scene() {
        return "msxjMaterialQuery";
    }

    /**
     * 将给定的对象转换为请求对象。
     * 此方法主要用于将接收到的业务对象转换为特定渠道的请求格式，以供外部系统调用。
     *
     * @param obj 需要转换的业务对象，它应该是一个字符串表示的请求体。
     * @return 转换后的请求对象，这个对象符合特定渠道的请求格式。
     */
    @Override
    public Request convertorToRequest(Object obj) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        String requestBody = obj.toString();
        // 配置化参数转换
        MsxjMaterialQueryRequest msxjMaterialQueryRequest = paramHandleService.requestConvert(requestBody, MsxjMaterialQueryRequest.class);
        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            msxjMaterialQueryRequest = (MsxjMaterialQueryRequest) convertService.convertorToRequest(obj, msxjMaterialQueryRequest);
        }
        super.setBizRequest(msxjMaterialQueryRequest);

        return msxjMaterialQueryRequest;
    }

    /**
     * 转换响应对象到数据传输对象（DTO）。
     * <p>
     * 该方法旨在将来自外部系统的响应对象转换为本系统使用的数据传输对象。数据传输对象是一种轻量级的对象，
     * 用于在系统之间传递数据。此方法的目的是为了抽象出一个通用的转换机制，以减少系统间的数据转换耦合。
     * </p>
     * <p>
     * 注意：当前实现返回null，表示该方法未完成或未使用。在实际应用中，应根据具体需求实现此方法。
     * </p>
     *
     * @param resp 响应对象，需要转换为DTO的对象。该对象可以是任何类型，具体取决于外部系统的响应结构。
     * @return 转换后的数据传输对象。当前实现返回null，表示未进行转换。
     */
    @Override
    protected Object convertToDto(Object resp) {
        return null;
    }

    /**
     * 根据渠道不同，转换异常响应。
     * 该方法旨在根据当前请求的渠道信息，选择对应的转换服务来处理异常响应，以实现渠道间的个性化响应格式。
     * 如果找不到对应的转换服务，则使用默认的异常转换处理。
     *
     * @param resp 异常响应体，包含具体的错误信息和状态码。
     * @return 转换后的异常响应。
     */
    @Override
    public Response exceptionConvertV2(ConfigRespVo resp) {
        // 获取当前请求的渠道信息
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);

        // 根据渠道信息获取相应的转换服务
        final IConvertService convertService = super.getConvertService(channel);

        // 如果找到了对应的转换服务，则使用该服务进行异常响应的转换
        if (convertService != null) {
            return convertService.exceptionConvertV2(resp, super.getBizRequest());
        }

        // 如果没有找到对应的转换服务，则使用默认的异常转换处理
        return super.exceptionConvertV2(resp);
    }

    /**
     * 将配置响应对象转换为DTO对象的V2版本。
     * 此方法主要用于处理来自ConfigRespVo对象的响应数据，将其转换为相应的DTO对象，
     * 以便于前端或下层服务进行进一步处理。方法中包含了对响应类型的检查、通用的响应转换，
     * 以及根据渠道不同进行的个性化转换处理。
     *
     * @param resp 配置响应对象，包含需要转换的响应数据。
     * @return 转换后的DTO对象，具体类型取决于转换服务的实现。
     * @throws ParamCheckException 如果响应对象的类型不匹配，则抛出参数检查异常。
     */
    @Override
    public Object convertToDtoV2(ConfigRespVo resp) {
        // 检查响应对象的resp类型是否为DefaultResponseBody，否则抛出异常
        PreconditionUtil.checkArgument(resp.getResp() instanceof DefaultResponseBody, () -> new ParamCheckException("MsxjMaterialQueryResponse Illegal"));

        // 调用paramHandleService将resp对象转换为通用的响应对象
        // 配置化参数转换
        Object response = paramHandleService.responseConvertV2(resp);

        // 从HttpReqContextLocal获取当前请求的渠道信息
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);

        // 根据渠道信息获取相应的转换服务
        final IConvertService convertService = super.getConvertService(channel);
        // 如果转换服务不为空，则使用转换服务对响应对象进行进一步的转换
        if (convertService != null) {
            response = convertService.convertToDtoV2(resp, response, super.getBizRequest());
        }
        return response;
    }

}
