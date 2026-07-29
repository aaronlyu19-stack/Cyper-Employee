package cn.caijiajia.lendengine.service.lend.v4.service.probizblock.impl;

import cn.caijiajia.hbapplycollector.common.resp.feign.UserApplyInfo;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.IdentificationInfoCheckConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.probizblock.SupplementChecker;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Date;
import java.util.List;

/**
 * 身份证补件项校验
 *
 * @author 付晓飞
 * @date 2023/5/6 1:58 下午
 */
@Slf4j
@Service
public class IdentificationInfoSupplementChecker implements SupplementChecker {

    private static final String IDENTIFICATION_CARD_VALID_DATE = "cardValidDate";
    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;
    @Autowired
    private Configs configs;

    @Override
    public BlockSupplementInfoType supplement() {
        return BlockSupplementInfoType.IDENTIFICATION_INFO;
    }

    @Override
    public boolean needSupplement(String uid) {
        // 判断是否上传过身份证 等影响件治理灰度全量后，此判断逻辑需要更新优化
        UserApplyInfo userApplyInfo = applyCollectorFeignClient.getUserApplyInfo(uid);
        // 存在身份证正反面、姓名、身份证号
        if (null == userApplyInfo || StringUtils.isEmpty(userApplyInfo.getIdCardFront())
                || StringUtils.isEmpty(userApplyInfo.getIdCardBack())
                || StringUtils.isEmpty(userApplyInfo.getName())
                || StringUtils.isEmpty(userApplyInfo.getIdentificationNo())) {
            log.info("预借款触发贷中产品补件流程，用户信息:{}", JSON.toJSONString(userApplyInfo));
            return true;
        }
        // 动态配置需要校验的信息：性别、民族、出生年月日、住址、身份证号、签发机关、有效期限
        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(userApplyInfo));
        List<IdentificationInfoCheckConfig> identificationInfoCheckConfigs = configs.getIdentificationInfoCheckConfigs();
        for (IdentificationInfoCheckConfig c : identificationInfoCheckConfigs) {
            if (StringUtils.isNotBlank(c.getField()) && c.isCheck()) {
                Object o = jsonObject.get(c.getField());
                if (ObjectUtils.isEmpty(o)) {
                    log.info("预借款触发贷中产品补件流程，补件项:{}, 用户信息:{}", c.getField(), JSON.toJSONString(userApplyInfo));
                    return true;
                }
                // 身份证有效期限校验
                if (IDENTIFICATION_CARD_VALID_DATE.equals(c.getField())) {
                    return checkIdentificationCardValidDate(userApplyInfo);
                }
            }
        }
        return false;
    }

    /**
     * 校验身份证有效期
     *
     * @param userApplyInfo 用户申请信息
     * @return 用户身份是否过期 true:已过期 false：未过期
     */
    private boolean checkIdentificationCardValidDate(UserApplyInfo userApplyInfo) {
        try {
            // 截取身份证有效期截止时间
            String cardValidDate = userApplyInfo.getCardValidDate();
            String[] date = cardValidDate.split("-");
            if (date.length < 2) {
                return true;
            }
            String effectiveTo = date[1];
            return DateUtil.firstDateBeforeSecond(DateUtil.convert2Date(effectiveTo, DateUtil.NYR_2), new Date());
        } catch (Exception e) {
            log.error("校验身份证有效期获取身份证截止时间异常", e);
        }
        return false;
    }

}
