package cn.caijiajia.channelcoreapi.service.user;


import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 获取api资产属性
 *
 * @author yuyizhao
 */
@Service("apiUserLabelService")
public class UserLabelService {

    /**
     * 先默认返回重资产，后续轻资产再优化
     *
     * @param uid     还呗uid
     * @param channel 渠道
     * @return api业务类型
     */
    public ApiBusinessTypeEnum getUserLabel(String uid, String channel) {
        if (StringUtils.isBlank(uid)) {
            return ApiBusinessTypeEnum.API_ASSET;
        }
        return ApiBusinessTypeEnum.API_ASSET;
    }
}
