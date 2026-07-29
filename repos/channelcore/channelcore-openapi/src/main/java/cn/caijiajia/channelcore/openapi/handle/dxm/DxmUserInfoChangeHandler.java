package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmUserInfoChangeRequest;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "dxmUserInfoChange", describe = "【接口】度小满用户信息变更通")
public class DxmUserInfoChangeHandler extends AbsRestFulHandlerService<DxmUserInfoChangeRequest, DefaultResponseBody> {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;

    @Override
    public void verifyParameter(DxmUserInfoChangeRequest dxmUserInfoChangeRequest) throws BizException {

    }

    @Override
    public DefaultResponseBody handle(DxmUserInfoChangeRequest dxmUserInfoChangeRequest) throws ServiceException {

        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(dxmUserInfoChangeRequest.getApplyNo(), SystemConstant.DXM_ROUTENAME);

        if (Objects.isNull(ua)) {
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getMsg());
        }
        // 转化时间格式
        String certValidStartDate = convertTimeFormat(dxmUserInfoChangeRequest.getCertValidStartDate());
        String certValidEndDate = convertTimeFormat(dxmUserInfoChangeRequest.getCertValidEndDate());
        UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                .uid(ua.getUid())
                .identificationNo(dxmUserInfoChangeRequest.getPrcid())
                .name(dxmUserInfoChangeRequest.getName())
                .cardValidDateBegin(certValidStartDate)
                .cardValidDateEnd(certValidEndDate)
                .nation(dxmUserInfoChangeRequest.getNationality())
                .sex("01".equals(dxmUserInfoChangeRequest.getSex()) ? "男" : ("02".equals(dxmUserInfoChangeRequest.getSex()) ? "女" : null))
                .occupationDesc(dxmUserInfoChangeRequest.getOccupation())
                .address(dxmUserInfoChangeRequest.getAddress())
                .build();
        if (StringUtils.isNotBlank(dxmUserInfoChangeRequest.getCertValidStartDate())
                && StringUtils.isNotBlank(dxmUserInfoChangeRequest.getCertValidEndDate())) {
            userApplyInfoSaveReq.setCardValidDate(certValidStartDate + "-" + certValidEndDate);
        }
        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq,SystemConstant.DXM_ROUTENAME);

        return DefaultResponseBody.success();
    }

    /**
     * 转换
     * @param request 请求体
     * @return 返回体
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object o) {
        return null;
    }

    /**
     * 转化时间格式
     * @param certValidStartDate  日期
     * @return 时间格式
     */
    public String convertTimeFormat(String certValidStartDate) {
        if (StringUtils.isNotBlank(certValidStartDate)) {
            return (certValidStartDate.contains(DateUtil.LONG_TERM_DESC) ?
                    DateUtil.LONG_TERM_FORMAT_VALUE :
                    DateUtil.convert2Str(DateUtil.conver2Date(certValidStartDate), DateUtil.THIRD_DATE_FORMAT));

        }
        return null;
    }

}
