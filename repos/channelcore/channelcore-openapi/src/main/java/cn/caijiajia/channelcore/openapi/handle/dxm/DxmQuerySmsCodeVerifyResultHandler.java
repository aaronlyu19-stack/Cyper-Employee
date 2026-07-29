package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.VcodeWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQuerySmsCodeVerifyResultRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQuerySmsCodeVerifyResultResponse;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "smsCodeVerifyResult", describe = "【接口】度小满验证码验证状态查询")
public class DxmQuerySmsCodeVerifyResultHandler extends AbsRestFulHandlerService<DxmQuerySmsCodeVerifyResultRequest, DxmQuerySmsCodeVerifyResultResponse> {

    @Autowired
    private VcodeWrapMapper vcodeWrapMapper;

    @Override
    public void verifyParameter(DxmQuerySmsCodeVerifyResultRequest request) throws BizException {

    }

    @Override
    public DxmQuerySmsCodeVerifyResultResponse handle(DxmQuerySmsCodeVerifyResultRequest request) throws ServiceException {
        int verifyStatus = 1;
        Vcode oneBySeqNo = vcodeWrapMapper.findOneBySeqNo(request.getSeqNo());
        if(Objects.isNull(oneBySeqNo) || BooleanUtils.isNotTrue(oneBySeqNo.getCheckPass())){
            verifyStatus = 2;
        }
        DxmQuerySmsCodeVerifyResultResponse dxmQuerySmsCodeVerifyResultResponse = new DxmQuerySmsCodeVerifyResultResponse();
        dxmQuerySmsCodeVerifyResultResponse.setVerifyStatus(verifyStatus);
        return dxmQuerySmsCodeVerifyResultResponse;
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
