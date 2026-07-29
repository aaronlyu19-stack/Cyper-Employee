package cn.caijiajia.customercenter.migration.synservice;

import cn.caijiajia.customercenter.migration.personas.po.UserContactInfo;
import cn.caijiajia.personas.common.resp.UserContactInfoResp;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 客户联系人服务
 *
 * @author 付晓飞
 * @date 2024/9/2 下午4:57
 */
@Component
public class UserContactService {

    @Resource
    private HandleCharacterService handleCharacterService;

    /**
     * 根据uid获取当前用户的联系人信息
     *
     * @param
     * @return
     */
    public UserContactInfoResp getLatestUserContactInfo(UserContactInfo data) {
        UserContactInfoResp resp = null;
        if (data != null) {
            resp = new UserContactInfoResp();
            handleCharacterService.filterUserContactInfo(data);
            BeanUtils.copyProperties(data, resp);
        }
        return resp;
    }


}
