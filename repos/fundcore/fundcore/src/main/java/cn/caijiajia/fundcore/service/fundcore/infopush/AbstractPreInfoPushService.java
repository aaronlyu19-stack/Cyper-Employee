package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import org.springframework.util.ObjectUtils;

import java.util.Objects;
import java.util.Optional;

public abstract class AbstractPreInfoPushService implements PreInfoPush {
    public static final String RETRY_NUMBER="retryNumber";
    public static final String RETRY_NUMBER_LIMIT="retryNumberLimit";
    @Override
    public PreInfoPushResultProcess preInfoPush(CommonInfoPushBo commonInfoPushBo) {
        Integer retryNumber = commonInfoPushBo.getAttch(RETRY_NUMBER, Integer.class);
        Integer attch = commonInfoPushBo.getAttch(RETRY_NUMBER_LIMIT, Integer.class);
        if(attch==null){
            attch=100;
        }
        if(retryNumber==null||attch==null){
            return null;
        }
        if(retryNumber>attch){
            return BizFlowPushResultProcess.PAUSED;
        }
        return null;
    }
}
