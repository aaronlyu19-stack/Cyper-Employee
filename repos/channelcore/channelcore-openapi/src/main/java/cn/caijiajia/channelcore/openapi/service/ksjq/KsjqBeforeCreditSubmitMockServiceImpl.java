package cn.caijiajia.channelcore.openapi.service.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.KsqbBeforeCreditSubmitMockServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;


/**
 * dev进件上传文件
 */
@Slf4j
@Service
@Profile(value = {"local", "dev"})
public class KsjqBeforeCreditSubmitMockServiceImpl extends KsqbBeforeCreditSubmitMockServiceImpl {

    @Override
    public String getCreditChannel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }


    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("KsjqBeforeCreditSubmitMockServiceImpl start");
    }


}
