package cn.caijiajia.channelcore.openapi.service.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.KsqbFilePushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 快手钱包对账文件推送
 *
 * @author wuxiaoxing
 * @date 2023/8/13 0:16
 */
@Service
@Slf4j
public class KsjqFilePushService extends KsqbFilePushService {

    @Override
    protected String tempPath() {
        return "/tmp/KSJQ";
    }

    @Override
    protected String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
