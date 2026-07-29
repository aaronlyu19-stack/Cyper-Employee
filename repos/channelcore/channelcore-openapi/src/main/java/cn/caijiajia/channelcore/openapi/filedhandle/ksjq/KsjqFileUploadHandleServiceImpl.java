package cn.caijiajia.channelcore.openapi.filedhandle.ksjq;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.filedhandle.ksqb.KsqbFileUploadHandleServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 文件上传处理
 *
 * @author wuxiaoxing
 * @date 2024/5/17 18:19
 */
@Service
public class KsjqFileUploadHandleServiceImpl extends KsqbFileUploadHandleServiceImpl {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.KSQB_FILE.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
