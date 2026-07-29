package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.entity.notify.credit.YqgCreditImgRequest;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.util.IOUtils;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;

/**
 * 洋钱罐图片下载
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class YqgResourceService {

    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private YqgNotifyService yqgNotifyService;

    /**
     * 文件下载并上传oss
     *
     * @param request
     * @return
     */
    public ImageInfoReq conventPhoto(YqgCreditImgRequest request) {
        PreconditionUtil.checkArgument(request != null, () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO));
        InputStream is = null;
        try {
            final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.YQG_ROUTENAME);
            final String uri = channelConfig.getCreditConfig().getFileDownloadNotify();
            final String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
            final String appId = channelConfig.getChannelBaseConfig().getAppId();
            // 下载文件
            String imgBase64 = yqgNotifyService.downloadPic(egressAlias, uri, appId, JSON.toJSONString(request));
            return ImageInfoReq.builder().imgBase64(imgBase64).build();
        } catch (Exception e) {
            log.warn(StrUtil.format("洋钱罐图片无法下载"), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
    }

}
