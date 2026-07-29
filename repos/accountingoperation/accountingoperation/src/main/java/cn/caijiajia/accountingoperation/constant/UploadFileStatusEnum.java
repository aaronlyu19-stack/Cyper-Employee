package cn.caijiajia.accountingoperation.constant;

import lombok.Data;

public enum UploadFileStatusEnum {

    NOT_UPLOADED(0, "未上传"),
    UPLOADING(1, "上传中"),
    UPLOADED(2, "已上传");

    private Integer code;
    private String desc;

    UploadFileStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
