package cn.caijiajia.hbloandeal.common.enums;


import cn.caijiajia.loanproduct.common.constant.DecisionPointNameEnum;

/**
 * Created by zhangrong on 16/9/6.
 */
public enum ApplyStepEnum {
    //TODO注释注释
    CONTRACT("已阅读协议", "0", 0, "", null, null, false, UserStatusEnum.CONTRACT, true),
    PHOTO_YT("已人脸识别", "1", 1, "getPhotoYTInfo", DecisionPointNameEnum.YT, "PHOTO_ST", true, UserStatusEnum.PHOTO, true),
    PHOTO_ST_AGAIN("已人脸识别", "1", 1, "getPhotoSTInfo", DecisionPointNameEnum.ST, "PHOTO_YT", true, UserStatusEnum.PHOTO, false),
    PHOTO_YT_AGAIN("已人脸识别", "1", 1, "getPhotoYTInfo", DecisionPointNameEnum.YT, "PHOTO_ST", true, UserStatusEnum.PHOTO, false),
    PHOTO_ST("已人脸识别", "1", 1, "getPhotoSTInfo", DecisionPointNameEnum.ST, "PHOTO_YT", true, UserStatusEnum.PHOTO, true),
    PHOTO_TC("已人脸识别", "1", 1, "getPhotoTCInfo", DecisionPointNameEnum.ST, "PHOTO_TC", true, UserStatusEnum.PHOTO, true),
    PHOTO_MEGVII("已人脸识别", "1", 1, "getPhotoTCInfo", DecisionPointNameEnum.ST, "PHOTO_TC", true, UserStatusEnum.PHOTO, true),
    IDENTIFICATION_NO_ST("已上传身份证", "2", 1, "getIdentificationNoInfo", null, null, false, UserStatusEnum.IDENTIFICATION_NO, true),
    IDENTIFICATION_NO_YT("已上传身份证", "2", 1, "getIdentificationNoInfo", null, null, false, UserStatusEnum.IDENTIFICATION_NO, true),
    IDENTIFICATION_NO_TC("已上传身份证", "2", 1, "getIdentificationNoInfo", null, null, false, UserStatusEnum.IDENTIFICATION_NO, true),
    IDENTIFICATION_NO_INPUT("已上传身份证","2",1,"getIdentificationNoInfo", null, null, false, UserStatusEnum.IDENTIFICATION_NO, true),
    IDENTIFICATION_NO_MEGVII("已上传身份证", "2", 1, "getIdentificationNoInfo", null, null, false, UserStatusEnum.IDENTIFICATION_NO, true),
    CREDIT_CARD("已上传信用卡", "3", 0, "getCreditCardInfo", null, null, false, UserStatusEnum.CREDIT_CARD, true),
    COMMON_INFO("已上传基本信息", "4", 1, "getCommonInfo", null, null, false, UserStatusEnum.COMMON_INFO, true),
    MOBILE_JXL("聚信利-已验证手机号", "5", 0, "getMobileJXLInfo", DecisionPointNameEnum.JXL, "MOBILE_R360", true, UserStatusEnum.VERIFY_MOBILE, true),
    MOBILE_R360("融360-已验证手机号", "5", 0, "getMobileRInfo", DecisionPointNameEnum.RONG360, "MOBILE_JXL", true, UserStatusEnum.VERIFY_MOBILE, true),
    MOBILE("已验证手机号", "5", 0, "getMobileInfo", DecisionPointNameEnum.MOBILE, "MOBILE_JXL", true, UserStatusEnum.VERIFY_MOBILE, true),
    MAIN("首页", "-1", 0, null, null, null, false, null, true),
    AUTO_AUDITING("自动审核", "6", 0, null, null, null, false, null, true),
    CREDIT_CARD_ERROR("信用卡识别错误", "-3", 0, null, null, null, false, null, true),
    PHOTO_QCOULD_YZT_AGAIN("已人脸识别", "1", 1, null, null, null, true, UserStatusEnum.PHOTO, false),
    PHOTO_V2_MEGVII_API_AGAIN("已人脸识别", "1", 1, null, null, null, true, UserStatusEnum.PHOTO, false);
    public static ApplyStepEnum formValue(String value){
        for(ApplyStepEnum applyStepEnum : ApplyStepEnum.values()){
            if( applyStepEnum.getValue().equals(value)){
                return applyStepEnum;
            }
        }
        return null;
    }

    private String describe;

    private String value;

    private Integer editable;

    private String infoMethod;

    private DecisionPointNameEnum defaultSupplier;

    private String prepareSupplier;

    private boolean isPrepareSupplier;

    private UserStatusEnum userStatusEnum;

    private boolean isMainFlow;

    public boolean isMainFlow() {
        return isMainFlow;
    }



    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public UserStatusEnum getUserStatusEnum() {
        return userStatusEnum;
    }


    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Integer getEditable() {
        return editable;
    }

    public String getInfoMethod() {
        return infoMethod;
    }

    public DecisionPointNameEnum getDefaultSupplier() {
        return defaultSupplier;
    }

    public void setDefaultSupplier(DecisionPointNameEnum defaultSupplier) {
        this.defaultSupplier = defaultSupplier;
    }

    public String getPrepareSupplier() {
        return prepareSupplier;
    }

    public boolean isPrepareSupplier() {
        return isPrepareSupplier;
    }

    public void setPrepareSupplier(boolean prepareSupplier) {
        isPrepareSupplier = prepareSupplier;
    }

    ApplyStepEnum(String describe, String value, Integer editable, String infoMethod, DecisionPointNameEnum defaultSupplier, String prepareSupplier, boolean isPrepareSupplier, UserStatusEnum userStatusEnum, boolean isMainFlow) {
        this.describe = describe;
        this.value = value;
        this.editable = editable;
        this.infoMethod = infoMethod;
        this.defaultSupplier = defaultSupplier;
        this.prepareSupplier = prepareSupplier;
        this.isPrepareSupplier = isPrepareSupplier;
        this.userStatusEnum = userStatusEnum;
        this.isMainFlow = isMainFlow;
    }

}
