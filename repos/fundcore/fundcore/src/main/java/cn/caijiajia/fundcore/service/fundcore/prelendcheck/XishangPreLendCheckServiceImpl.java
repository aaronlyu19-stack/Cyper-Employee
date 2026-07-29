package cn.caijiajia.fundcore.service.fundcore.prelendcheck;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.division.DivisionCodeResp;
import cn.caijiajia.fundcore.feign.obtiandata.resp.mobile.MobileInfoResp;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.ObtainDeviceService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.division.ObtainDivisionService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.mobile.ObtainMobileService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
@SupportBank(value = BankEnum.XISHANG)
public class XishangPreLendCheckServiceImpl implements PreLendCheckService {

    private List<String> cityProvince = Lists.newArrayList("上海", "北京", "天津", "重庆");

    @Autowired
    private ObtainMobileService mobileService;
    @Autowired
    private ObtainDivisionService obtainDivisionService;
    @Autowired
    private ObtainDeviceService deviceService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public CheckResult check(LendTransBo lendTransBo) {
        //手机号码输入项判断是否存在
        MobileInfoResp mobileInfo = mobileService.getMobileInfo(lendTransBo.getLendForm().getPhoneNo(), FeatureKeyConstant.MOBILE_HOME_PROVINCE);
        if (Objects.isNull(mobileInfo)) {
            return CheckResult.builder().result(false).msg("用户" + lendTransBo.getUid() + "输入项:" + FeatureKeyConstant.MOBILE_HOME_PROVINCE + "信息不存在").build();
        }
        String province = mobileInfo.getProvince();
        if (cityProvince.contains(mobileInfo.getProvince())) {
            province = province + "市" + mobileInfo.getCity();
        } else {
            province = province + "省" + mobileInfo.getCity();
        }
        //行政编码
        DivisionCodeResp dvisionInfo = obtainDivisionService.getDvisionInfo(province);
        if (dvisionInfo == null || dvisionInfo.getAreaCode() == null) {
            return CheckResult.builder().result(false).msg("用户" + lendTransBo.getUid() + "输入项:getDvisionInfo,信息不存在").build();
        }
        lendTransBo.getDataJson().put("phoneAreaInfo", province);
        lendTransBo.getDataJson().put("phoneAreaCode", dvisionInfo.getCityCode());

        //设备信息不存在或者客户ip空，放款失败
        DeviceInfoDetailBo deviceInfo = deviceService.getUserLatestDeviceInfo(lendTransBo.getUid());
        if (deviceInfo == null || StringUtils.isBlank(deviceInfo.getClientIp())) {
            UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(lendTransBo.getUid());
            if (userApplyInfoResp == null || StringUtils.isBlank(userApplyInfoResp.getIp())) {
                return CheckResult.builder().result(false).msg("用户ip信息不存在").build();
            }
        }
        return CheckResult.builder().result(true).msg(SUCCESS).build();
    }
}
