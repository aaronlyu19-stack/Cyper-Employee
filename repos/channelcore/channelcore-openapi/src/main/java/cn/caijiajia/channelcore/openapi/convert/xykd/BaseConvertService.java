package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.openapi.constant.xykd.ResCode;
import cn.caijiajia.channelcore.openapi.entity.xykd.Response;
import org.apache.commons.lang3.StringUtils;

/**
 * <pre>
 * 参数映射服务基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
public class BaseConvertService {

    /**
     * 响应成功
     *
     * @param data
     * @return
     */
    public Response success(Object data) {
        return Response.builder()
                .content(Response.Content.builder()
                        .errCode(ResCode.SUCCESS.getCode())
                        .errStr(ResCode.SUCCESS.getMsg())
                        .data(data)
                        .build())
                .timestamp(timestamp())
                .build();
    }

    /**
     * 业务异常
     *
     * @param errorMessage
     * @return
     */
    public Response bizError(String errorMessage) {
        return Response.builder()
                .content(Response.Content.builder()
                        .errCode(ResCode.BIZ_ERROR.getCode())
                        .errStr(StringUtils.defaultIfBlank(errorMessage, ResCode.BIZ_ERROR.getMsg()))
                        .build())
                .timestamp(timestamp())
                .build();
    }

    /**
     * 异常返回
     * @param resCode
     * @param errorMessage
     * @return
     */
    public Response error(ResCode resCode,String errorMessage) {
        return Response.builder()
                .content(Response.Content.builder()
                        .errCode(resCode.getCode())
                        .errStr(StringUtils.defaultIfBlank(errorMessage, ResCode.BIZ_ERROR.getMsg()))
                        .build())
                .timestamp(timestamp())
                .build();
    }


    private long timestamp(){
        long timestamp = System.currentTimeMillis() / 1000;
        return timestamp >= Integer.MAX_VALUE ? 999999 : timestamp;
    }
}
