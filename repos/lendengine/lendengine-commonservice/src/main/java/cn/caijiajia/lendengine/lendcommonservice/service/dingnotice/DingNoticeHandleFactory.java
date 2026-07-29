package cn.caijiajia.lendengine.lendcommonservice.service.dingnotice;

import cn.caijiajia.lendengine.common.bo.dingnotice.DingNoticeBaseBo;
import cn.caijiajia.lendengine.common.constant.DingNoticeItemEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.SpringContextHelper;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundconfig.service.dingnotice
 * @BelongsProject: fundconfig
 * @Description：钉钉通知处理类获取
 * @date 2023-10-30 15:33
 * @Version 1.0
 */
@Slf4j
@Service
public class DingNoticeHandleFactory {

    /**
     * 获取处理类
     *
     * @param scene 场景
     * @return 处理类
     */
    public AbstractDingNoticeBaseService<DingNoticeBaseBo> getProcessService(String scene) {
        try {
            String beanName = DingNoticeItemEnum.getServiceBeanName(scene);
            if (Objects.isNull(beanName)) {
                throw new CjjClientException();
            }
            return SpringContextHelper.getBean(beanName);
        } catch (Exception e) {
            log.info("获取钉钉通知处理类异常：", e);
            return null;
        }
    }

}
