package cn.caijiajia.hbloandeal.service.helper;

import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zhuoLing2298
 * @description LendLocationHelper
 * @date 2021/10/29 7:00 下午
 */
@Component
@Slf4j
public class LendLocationHelper {

    @Autowired
    private Configs configs;

    @Resource
    private CustomerSdkSupportService customerSdk;

    /**
     * 详细描述文案
     **/
    public static final String LEND_LOCATION_DESC = "lendLocationDesc";
    /**
     * 默认文案
     **/
    public static final String DEFAULT_LOCATION_CONTENT = "defaultLocationContent";
    /**
     * 以上均不是选项展示文案
     **/
    public static final String NONE_MATCH_LOCATION_DESC = "noneMatchLocationDesc";
    /**
     * 以上均不是选项
     */
    public static final String NONE_MATCH_LOCATION_LABEL = "noneMatchLocationLabel";


    /**
     * 获取页面配置信息
     *
     * @param bizType
     * @return
     */
    public LendV2PageBo getLendPageConfigBo(String bizType) {
        LendV2PageBo pageBo = new LendV2PageBo();
        LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(pageBo);
        if (!Objects.isNull(configs.getLendV2PageConfig())) {
            return configs.getLendV2PageConfig().getOrDefault(LendV3Constants.RISK_BLOCK_DEFAULT, pageBo);
        }
        return lendV2PageBo;
    }

    /**
     * 以上均不是展示转换
     *
     * @param location
     */
    public String convertLabelContent(String location, Map<String, String> scriptConfig) {
        if (location.contains(CommonConstants.SLASH)) {
            return location.replace(CommonConstants.SLASH, StringUtils.EMPTY);
        }
        String noneMatchLocationDesc = scriptConfig.get(NONE_MATCH_LOCATION_DESC);
        String noneMatchLocationLabel = scriptConfig.get(NONE_MATCH_LOCATION_LABEL);
        if (location.equals(noneMatchLocationLabel) && StringUtils.isNotBlank(noneMatchLocationDesc)) {
            return noneMatchLocationDesc;
        }
        return location;
    }

    /**
     * 查询用户居住地地址
     *
     * @param uid
     */
    public String queryUserLocationAddress(String uid) {
        try {
            // 客户中心sdk迁移
            List<UserApplyInfoResp> userApplyInfoList = customerSdk.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());
            if (CollectionUtils.isEmpty(userApplyInfoList)) {
                return null;
            }
            return userApplyInfoList.get(0).getIdentAddress();
        } catch (Exception e) {
            log.warn("查询用户居住地地址信息失败，uid:{}", uid);
        }
        return null;
    }
}
