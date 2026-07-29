package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PhotoTypeEnum {

    FACEPHOTO("/face/photo/", "人脸识别照片"),
    FACEVIDEO("/face/video/", "人脸识别视频"),
    IDCARDPHOTO("/idCard/photo/", "身份证照片");

    private String path;
    private String description;

}

