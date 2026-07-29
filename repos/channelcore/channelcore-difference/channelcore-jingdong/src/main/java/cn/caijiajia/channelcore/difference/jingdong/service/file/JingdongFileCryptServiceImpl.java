package cn.caijiajia.channelcore.difference.jingdong.service.file;

import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.web.filter.util.DesSecurityManager;
import cn.caijiajia.channelcore.enums.TradeFileTypeEnum;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.file.IFileCryptService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * <pre>
 * 京东文件加解密服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/25
 */
@Slf4j
@Service
public class JingdongFileCryptServiceImpl implements IFileCryptService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return JingdongSystemConstant.RouteName_Code;
    }

    @Override
    public String[] fileTypes() {
        return new String[]{TradeFileTypeEnum.LEND.getFileType(), TradeFileTypeEnum.OVER_DUE.getFileType()};
    }

    @Override
    public String encrypt(String fileData) {
        JSONObject channelParams = configsUtil.getChannelParam(channel());
        byte[] bt;
        try {
            bt = DesSecurityManager.encrypt(fileData.getBytes(StandardCharsets.UTF_8), DesSecurityManager.format(channelParams.getString("desKey")));
        } catch (Exception e) {
            log.error("JingdongFileCryptService", e);
            throw new RuntimeException(e);
        }
        return Base64.getEncoder().encodeToString(bt);
    }

    @Override
    public String decrypt(String fileData) {
        return null;
    }
}
