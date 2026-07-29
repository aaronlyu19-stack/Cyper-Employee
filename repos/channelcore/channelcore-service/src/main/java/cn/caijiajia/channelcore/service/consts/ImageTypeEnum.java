package cn.caijiajia.channelcore.service.consts;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2023-04-03 4:02 下午
 */
public enum ImageTypeEnum {

    IDCARD_FRONT("身份证正面"),
    IDCARD_BACK("身份证反面"),
    FACE_PHOTO("人脸大头照"),
    FACE01("人脸第一张"),
    FACE02("人脸第二张"),
    FACE03("人脸第三张"),
    FACE04("人脸第四张")
    ;

    private String desc;

    ImageTypeEnum(String desc) {
        this.desc = desc;
    }

}
