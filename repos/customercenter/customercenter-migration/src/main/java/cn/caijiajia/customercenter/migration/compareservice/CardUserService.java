package cn.caijiajia.customercenter.migration.compareservice;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.migration.card.mapper.CardUserMapper;
import cn.caijiajia.customercenter.migration.card.po.User;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 卡实名用户服务
 *
 * @author 付晓飞
 * @date 2024/8/28 下午7:35
 */
@Component
public class CardUserService {

    @Resource
    private CardUserMapper cardUserMapper;

    /**
     * 查询卡实名用户
     * @param uid   用户id
     * @return  用户实名信息
     */
    public UserRealInfo queryUserRealInfo(String uid) {
        Condition<User> condition = new Condition<>(cn.caijiajia.customercenter.migration.personas.po.User.class);
        condition.and().andEqual(User::getUid, uid);
        User user = cardUserMapper.findOne(condition);
        return convert(user);
    }

    /**
     * 数据转换
     * @param user  卡实名用户
     * @return  用户实名信息
     */
    public static UserRealInfo convert(User user) {
        if (user == null) {
            return null;
        }
        UserRealInfo userVo = new UserRealInfo();
        userVo.setCertificateNo(user.getCertificateNo());
        userVo.setCertificateType(user.getCertificateType());
        userVo.setUid(user.getUid());
        userVo.setUname(user.getName());
        return userVo;
    }

}
