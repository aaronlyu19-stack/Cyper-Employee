package cn.caijiajia.channelcore.openapi.service.hello;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 贷中补件
 */
@Service
@Slf4j
public class HelloBeforeLendSubmitServiceImpl implements IBeforeLendSubmitService {

    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Autowired
    private LendTrackingService lendTrackingService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.HELLO_ROUTENAME;
    }

    /**
     * 在提交借呗申请前执行的前置检查和数据处理。
     * 这个方法主要完成以下功能：
     * 1. 从借呗申请参数中提取基本信息；
     * 2. 保存影像文件；
     * 3. 更新身份证有效期信息；
     * 4. 发送更新用户申请信息的请求。
     *
     * @param lendParams 借呗申请参数，包含原始请求信息和用户标识等。类型为LendParams。
     * @return 返回一个布尔值，如果处理成功返回true，否则返回false。
     */
    @Override
    public Boolean beforeLendSubmit(LendParams lendParams) {
        //补件并埋点
        lendTrackingService.tracking(lendParams,this::sceneSupplyment,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,
                lendParams.getUid(), lendParams.getChannel(),lendParams.getLoanLifeToken());

        return Boolean.TRUE;
    }

    private void sceneSupplyment(LendParams lendParams){
        UserBaseInfoReq userBaseInfoBO = Objects.nonNull(lendParams.getUserBaseInfoBO()) ? lendParams.getUserBaseInfoBO() : new UserBaseInfoReq();
        LBSInfoReq lbsInfoBO = Objects.nonNull(lendParams.getLbsInfoBO()) ? lendParams.getLbsInfoBO() : new LBSInfoReq();
        if (StringUtils.isAllBlank(userBaseInfoBO.getCompanyAddress(), userBaseInfoBO.getCompanyName(), userBaseInfoBO.getWorkType(),
                lbsInfoBO.getMeridian(), lbsInfoBO.getParallel())
                && Objects.isNull(userBaseInfoBO.getMarriageEnum())) {
            return;
        }
        Map<String, Object> userApplyInfo = new HashMap<>();
        if (StringUtils.isNoneBlank(lbsInfoBO.getMeridian(), lbsInfoBO.getParallel())) {
            //经度
            userApplyInfo.put("meridian", lbsInfoBO.getMeridian());
            //纬度
            userApplyInfo.put("parallel", lbsInfoBO.getParallel());
        }
        if (StringUtils.isNotBlank(userBaseInfoBO.getCompanyAddress())) {
            //公司地址
            userApplyInfo.put("companyAddress", userBaseInfoBO.getCompanyAddress());
        }
        if (StringUtils.isNotBlank(userBaseInfoBO.getCompanyName())) {
            //公司名称
            userApplyInfo.put("companyName", userBaseInfoBO.getCompanyName());
        }
        if (Objects.nonNull(userBaseInfoBO.getMarriageEnum())) {
            //婚姻状况
            userApplyInfo.put("marriage", userBaseInfoBO.getMarriageEnum().getDesc());
        }
        if (StringUtils.isNotBlank(userBaseInfoBO.getWorkType())) {
            //职业
            userApplyInfo.put("workType", userBaseInfoBO.getWorkType());
        }
        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(lendParams.getUid());
        sceneSupplymentReq.setChannel(lendParams.getChannel());
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
        sceneSupplymentReq.setPersonInfo(PersonInfo.builder().userApplyInfo(userApplyInfo).build());
        applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
    }


}
