package cn.caijiajia.channelcore.components.common;


import cn.caijiajia.channelcore.utils.ParamsValidationUtil;
import org.springframework.stereotype.Component;

/**
 * 校验相关服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Component
public class HibernateValidateService {

    /**
     * 校验对象
     *
     * @param object 对象
     */
    public void validate(Object object) {
        ParamsValidationUtil.validate(object);
    }
}
