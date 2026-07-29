package cn.caijiajia.channelcore.difference.skzx.controller;

import cn.caijiajia.channelcore.difference.skzx.config.SkzxAreaConfig;
import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxCreditInfoSyncResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxArea;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxH5CreditInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import cn.caijiajia.channelcore.difference.skzx.mapstruct.SkzxCreditInfoMapping;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxCreditSyncService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * <strong>业务主入口</strong>
 *
 * @author shaowei.duan
 */
@Slf4j
@Controller
@ResponseBody
@RequestMapping(value = "/api/skzx")
public class SkzxH5Contoller {

    @Autowired
    private SkzxAreaConfig skzxAreaConfig;
    @Autowired
    private SkzxCreditSyncService skzxCreditSyncService;

    /**
     * H5审核信息提交
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/saveCreditInfo", method = {RequestMethod.GET, RequestMethod.POST})
    public Response saveCreditInfo(@RequestBody SkzxH5CreditInfo request) {
        final String creditApplyNo = request.getCreditApplyNo();
        try {
            ValidateUtil.validate(request);
            final UserInfoSync userInfoSync = SkzxCreditInfoMapping.INSTANCE.toUserInfoSync(request);
            final CompanyInfoSync companyInfoSync = SkzxCreditInfoMapping.INSTANCE.toCompanyInfoSync(request);
            return skzxCreditSyncService.creditInfoSync(request.getUserId(), request.getCreditApplyNo(), userInfoSync, companyInfoSync);
        } catch (Exception e) {
            log.error("saveCreditInfo param error by creditApplyNo {}", creditApplyNo, e);
            String errorCode = ChannelBusinessErrorEnum.SERVICE_ERROR.getCode();
            String errorMsg = ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg();
            if (e instanceof BizException) {
                errorCode = ((BizException) e).getErrorCode();
                errorMsg = ((BizException) e).getErrorMessage();
            }
            return SkzxCreditInfoSyncResponse.builder()
                    .status(CommonResult.F.name())
                    .resultCode(errorCode)
                    .resultMsg(errorMsg)
                    .build();
        } finally {
            if (HttpReqContextLocal.get() != null) {
                HttpReqContextLocal.clear();
            }
        }

    }

    /**
     * H5行政区域代码查询
     *
     * @return
     */
    @RequestMapping(value = "/queryAreaList", method = RequestMethod.GET)
    public List<SkzxArea> queryAreaList() {
        return skzxAreaConfig.getSkzxAreas();
    }

}
