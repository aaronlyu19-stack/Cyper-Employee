package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import com.alibaba.fastjson.util.IOUtils;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;

/**
 * 新流程-上传到imgData
 */
@Slf4j
@Service
public class TckjResourceNewService {
    @Autowired
    private FileService fileService;

    public ImageInfoReq conventPhoto(String url) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(url), () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO));
        InputStream is = null;
        try {
            // 下载文件
            is = fileService.downThirdFile(url);
            String imgBase64 = Base64Utils.inputStream2Base64(is);
            return ImageInfoReq.builder().imgBase64(imgBase64).build();
        } catch (Exception e) {
            log.error(StrUtil.format("58同城图片无法下载 imgObj:{}", url), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
    }

}
