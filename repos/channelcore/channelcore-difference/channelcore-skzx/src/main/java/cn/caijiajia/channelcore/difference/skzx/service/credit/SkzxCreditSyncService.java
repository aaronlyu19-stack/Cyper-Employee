package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxCreditInfoSyncRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxCreditInfoSyncResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxResponseWrapper;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.hutool.json.JSONUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <pre>
 * 360数科智信审核信息同步
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/23
 */
@Service
public class SkzxCreditSyncService {

    @Resource
    private CommonService commonService;

    /**
     * 360数科智信审核信息同步
     * @param userId
     * @param creditApplyNo
     * @param userInfo
     * @param companyInfo
     * @return
     */
    public SkzxCreditInfoSyncResponse creditInfoSync(String userId, String creditApplyNo, UserInfoSync userInfo, CompanyInfoSync companyInfo) {
        SkzxCreditInfoSyncRequest creditInfoSyncRequest = SkzxCreditInfoSyncRequest.builder()
                .userId(userId)
                .creditApplyNo(creditApplyNo)
                .userInfo(userInfo)
                .companyInfo(companyInfo)
                .build();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD,"syncCreditInfo");
        final SkzxBizResponse skzxBizResponse = commonService.egressPost(SystemChannel.SKZX.getChannel(), "creditSync", creditInfoSyncRequest, null, SkzxBizResponse.class);
        if (skzxBizResponse != null) {
            final String output = skzxBizResponse.getOutput();
            if (StringUtils.isNotBlank(output) && JSONUtil.isJson(output)) {
                return JSONUtil.toBean(output, SkzxCreditInfoSyncResponse.class);
            }
        }
        return SkzxCreditInfoSyncResponse.builder()
                .status(CommonResult.F.name())
                .resultCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                .resultMsg("syncCreditInfo failed")
                .build();
    }
}
