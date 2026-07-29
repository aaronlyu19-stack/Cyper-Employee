package cn.caijiajia.channelcoreapi.integration.imagedata;

import cn.caijiajia.channelcoreapi.constants.imagedata.ImageScene;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * <pre>
 * 调用CreditCore应用相关接口委托类
 * http://wiki.caijj.net/pages/viewpage.action?pageId=330403865
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface IImageDataDelegator extends IDelegator {

    /**
     * 批量保存身份证影像件信息
     *
     * @param channel     渠道
     * @param uid         内部用户id
     * @param imageScene  影像业务场景
     * @param bizSerial   业务流水号
     * @param imageDataBO 影像件信息
     */
    void saveIdCardImg(String channel, String uid, ImageScene imageScene, String bizSerial, ImageDataBO imageDataBO);

    /**
     * 保存人脸影像件信息
     *
     * @param channel     渠道
     * @param uid         内部用户id
     * @param imageScene  影像业务场景
     * @param bizSerial   业务流水号
     * @param imageDataBO 影像件信息
     */
    void saveFaceImg(String channel, String uid, ImageScene imageScene, String bizSerial, ImageDataBO imageDataBO);


    /**
     * 校验图片质量
     *
     * @param imgBase64 图片base64编码
     */
    void checkPhotoValid(String imgBase64);
}
