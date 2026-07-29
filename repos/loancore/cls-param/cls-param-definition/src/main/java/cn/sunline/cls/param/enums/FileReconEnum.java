package cn.sunline.cls.param.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.EnumUtils;

import java.util.List;

@AllArgsConstructor
@Getter
public enum FileReconEnum {

    ZYXFBANK("13","d.loancorejob.zyxf.intsyndata.file", "中原分润"),
    MEITUAN("14","d.loancorejob.meituan.recondata.file", "美团"),
    HAIERCFC("15","d.loancorejob.haiercfc.recondata.file", "海尔分润"),
    ZHONGANFENRUN("17","d.loancorejob.zhonganfenrun.recondata.file", "众安分润"),

    ZYXFBANKV4("18","d.loancorejob.zyxfbankv4.recondata.file", "中原消金4期"),
    ZYXJBANK("19","d.loancorejob.zyxfbankv5.recondata.file", "中原消金5期")

    ;

    private String key;
    private String interfaceId;

    private String desc;

    public static FileReconEnum getEnumByBizName(String key) {
        List<FileReconEnum> enumList = EnumUtils.getEnumList(FileReconEnum.class);
        for (FileReconEnum fileReconEnum : enumList) {
            if (fileReconEnum.getKey().equals(key)) {
                return fileReconEnum;
            }
        }
        return null;
    }
}
