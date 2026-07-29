package cn.caijiajia.channelcore.openapi.exception.dxm;

import cn.caijiajia.channelcore.config.service.difference.IExceptionHandleService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 小赢快贷通用异常处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Service
public class DxmExceptionHandleServiceImpl implements IExceptionHandleService {

    @Override
    public Object handle(Throwable throwable, Object request) {
        return this.response(throwable, DxmResCode.WRONG_ERROR);
    }

    private DxmResponse response(Throwable throwable, DxmResCode resCode) {
        return DxmResponse.builder()
                .data(
                        DxmResponse.ResponseData.builder()
                                .respCode(resCode.getCode())
                                .respMsg(StringUtils.defaultIfBlank(throwable.getMessage(), "业务异常"))
                                .timestamp(String.valueOf(System.currentTimeMillis()))
                                .build()
                )
                .build();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
