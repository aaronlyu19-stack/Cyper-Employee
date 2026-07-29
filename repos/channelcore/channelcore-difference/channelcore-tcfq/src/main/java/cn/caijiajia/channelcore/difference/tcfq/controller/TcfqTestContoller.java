package cn.caijiajia.channelcore.difference.tcfq.controller;

import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqDownImgRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqDownImgResponse;
import cn.caijiajia.channelcore.difference.tcfq.service.credit.TcfqUserImageService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Map;

/**
 * <strong>业务主入口</strong>
 *
 * @author shaowei.duan
 */
@Slf4j
@Controller
@RequestMapping(value = "/api_tcfq")
public class TcfqTestContoller extends BaseController {

    @Resource
    private CommonService commonService;
    @Autowired
    private TcfqUserImageService tcfqUserImageService;

    @RequestMapping(value = "/test/openapi/v2/pic/trans", method = {RequestMethod.GET, RequestMethod.POST})
    public void picTrans(@RequestParam("url") String url, HttpServletResponse resp) {
        try {
            tcfqUserImageService.getUserImages(url,url,url);
            String file = this.conventPhoto("faceReconImageId", url, "TCFQ");
            byte[] ImgContainer = Base64.getDecoder().decode(file);
            final ByteArrayInputStream inputStream = new ByteArrayInputStream(ImgContainer);
            ServletOutputStream outputStream = resp.getOutputStream();
            IOUtils.copy(inputStream, outputStream);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String conventPhoto(String imgKey, String imgId, String channel) {
        ByteArrayInputStream byteArray_is = null;
        try {
            Map<String, String> header = Maps.newHashMap();
            header.put("businessType", "01");
            header.put("Content-Type", "application/json;charset=UTF-8");
            TcfqDownImgRequest imgRequest = new TcfqDownImgRequest();
            imgRequest.setFileId(imgId);
            HttpReqContextLocal.creation();
            HttpReqContextLocal.getArgs().put("activityCode", "010023");
            //下载文件
            TcfqDownImgResponse response = commonService.egressPost(channel, "downloadImgUri", imgRequest, header, TcfqDownImgResponse.class);
            if (response == null
                    || !response.success()
                    || StringUtils.isBlank(response.getFileContent())) {
                log.error("甜橙分期下载图片内容为空.");
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
            }
            return response.getFileContent();
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..imageKey:" + imgKey + ";imgId:" + imgId, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            com.alibaba.fastjson.util.IOUtils.close(byteArray_is);
        }
    }

}
