package cn.caijiajia.hbloandeal.common.enums;

/**
 * Created by qmac on 17/3/28.
 */
public enum ReapplyStatusEnum {

    NOT_START(1,"未开始"), IN_PROGRESS(2,"申请中"), FINISHED_ACCEPTED(3,"申请通过"), FINISHED_DENIED(4,"申请失败");

    private int code;

    private String desc;

    ReapplyStatusEnum(int code, String desc){
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static ReapplyStatusEnum fromCode(int code){
        for(ReapplyStatusEnum reapplyStatusEnum : ReapplyStatusEnum.values()){
            if( reapplyStatusEnum.getCode() == code){
                return reapplyStatusEnum;
            }
        }
        return null;
    }
}
