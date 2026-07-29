package cn.caijiajia.channelcore.openapi.convert.dxm;

import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * <pre>
 * 参数映射服务基类
 * </pre>
 *
 * @author wangtaotao--
 * @date 2023/6/14
 */
@Slf4j
public class DxmBaseConvertService {

    /**
     * 响应成功
     *
     * @param data
     * @return
     */
    public DxmResponse success(Object data) {
        return DxmResponse.builder()
                .data(
                        DxmResponse.ResponseData.builder()
                                .respCode("0")
                                .respMsg("success")
                                .timestamp(String.valueOf(System.currentTimeMillis()))
                                .bizMsg(data)
                                .build()
                )
                .build();
    }

    /**
     * 业务异常
     *
     * @return
     */
    public DxmResponse error(DxmResCode resCode, String errorMessage) {
        log.info("dxm convert error: {}", errorMessage);
        return DxmResponse.builder()
                .data(
                        DxmResponse.ResponseData.builder()
                                .respCode(resCode.getCode())
                                .respMsg(DxmResCode.ARG_ERROR.equals(resCode) ? String.format("参数%s错误",errorMessage) : resCode.getMsg())
                                .timestamp(String.valueOf(System.currentTimeMillis()))
                                .build()
                )
                .build();
    }

    /**
     * 返回response,在resCode=ARG_ERROR的场景下不格式化错误信息
     * @param resCode 返回code
     * @param errorMessage 错误信息
     * @return DxmResponse
     */
    public DxmResponse errorWithoutFormatMsg(DxmResCode resCode, String errorMessage) {
        log.info("dxm convert error: {}", errorMessage);
        return DxmResponse.builder()
                .data(
                        DxmResponse.ResponseData.builder()
                                .respCode(resCode.getCode())
                                .respMsg(errorMessage)
                                .timestamp(String.valueOf(System.currentTimeMillis()))
                                .build()
                )
                .build();
    }

    /**
     * 还款交易中状态转换
     * 当遇到特定的错误码和包含特定错误信息时，将还款交易的状态转换为处理中的状态
     * 这是为了更好地向用户反馈交易的当前状态，而不是直接返回一个错误
     *
     * @param resCode 错误码，用于判断交易的状态
     * @param errorMessage 错误信息，用于进一步判断交易是否正在处理中
     * @return 转换后的错误码，如果满足条件，则返回正在处理中的状态码
     */
    public DxmResCode convertPayingStatus(DxmResCode resCode,String errorMessage){
        if (DxmResCode.WRONG_ERROR.equals(resCode) && StringUtils.isNotBlank(errorMessage) && StringUtils.contains(errorMessage,"还款交易正在处理中")) {
            return DxmResCode.F30005;
        }
        return resCode;
    }
}
