package cn.caijiajia.hbloandeal.service.lendApplet;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.APP_LET_R_C;

@Slf4j
@Service
public class AppletSupportService {

    @Resource
    private Configs configs;


    /**
     * 是否击中小程序灰度
     * @return  boolean true 击中
     */
    public boolean isHitGray(){
        try{
            String rc = StringUtil.isNotEmptyToString(ParameterThreadLocal.getRequestChannel());
            if (CollectionUtils.isNotEmpty(configs.getWebappChannels()) && configs.getWebappChannels().contains(rc)) {
                return true;
            }
            if (APP_LET_R_C.equals(rc)) {
                return true;
            }
            return false;
        }catch (Exception e){
            log.info("获取小程序灰度异常");
        }
        return false;
    }
}
