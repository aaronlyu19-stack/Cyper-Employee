package cn.caijiajia.channelcore.openapi.exception.xykd;

import cn.caijiajia.channelcore.config.service.difference.IExceptionHandleService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.constant.xykd.ResCode;
import cn.caijiajia.channelcore.openapi.entity.xykd.Response;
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
@Service("xykdExceptionHandleServiceImpl")
public class ExceptionHandleServiceImpl implements IExceptionHandleService {

    @Override
    public Object handle(Throwable throwable, Object request) {
        if (throwable instanceof ServiceException || throwable instanceof BizException) {
            return this.response(throwable, ResCode.BIZ_ERROR);
        }
        return this.response(throwable, ResCode.SYSTEM_ERROR);
    }

    private Response response(Throwable throwable, ResCode resCode) {
        return Response.builder()
                .content(Response.Content.builder()
                        .errCode(resCode.getCode())
                        .errStr(StringUtils.defaultIfBlank(throwable.getMessage(), resCode.getMsg()))
                        .build())
                .build();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}
