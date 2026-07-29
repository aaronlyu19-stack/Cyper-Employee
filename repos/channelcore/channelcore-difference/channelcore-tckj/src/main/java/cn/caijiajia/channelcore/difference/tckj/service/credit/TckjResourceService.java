package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.util.IOUtils;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
public class TckjResourceService {
    @Autowired
    private FileService fileService;

    public ImageInfoReq conventPhoto(String url, PhotoTypeEnum photoTypeEnum) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(url), () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO));
        InputStream is = null;
        try {
            // 下载文件
            is = fileService.downThirdFile(url);
            String fileName = UUID.randomUUID().toString();
            return fileService.uploadFile(is, SystemConstant.TCKJ_ROUTENAME, fileName, photoTypeEnum);
        } catch (Exception e) {
            log.error(StrUtil.format("58同城图片无法下载 imgObj:{}", url), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
    }

}
