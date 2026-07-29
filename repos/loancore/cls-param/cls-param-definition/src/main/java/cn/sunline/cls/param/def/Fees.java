package cn.sunline.cls.param.def;

/**
 * @author zzq
 * @date 2020/5/7
 * 自定义费项
 */
public class Fees {

    private String code ;

    private String desc ;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    @Override
    public String toString() {
        return "Fees{" +
                "code='" + code + '\'' +
                ", desc='" + desc + '\'' +
                '}';
    }
}
