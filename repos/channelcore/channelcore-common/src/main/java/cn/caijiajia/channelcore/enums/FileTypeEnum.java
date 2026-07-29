
package cn.caijiajia.channelcore.enums;

public enum FileTypeEnum {
    idCardFront("身份证-正面照片"),
    idCardBack("身份证-反面照片"),
    facePhoto("照片 -大头照"),
    photo1("照片1"),
    photo2("照片2"),
    photo3("照片3"),
    photo4("照片4"),
    other("其他");

    private String desc;

    FileTypeEnum(String desc) {
        this.desc = desc;
    }
}
