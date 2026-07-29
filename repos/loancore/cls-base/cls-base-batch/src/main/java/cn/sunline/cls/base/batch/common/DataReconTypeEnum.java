package cn.sunline.cls.base.batch.common;


import cn.sunline.common.annotation.enums.EnumInfo;

import java.util.Arrays;
import java.util.List;

@EnumInfo({
        "U|未处理",
        "S|成功",
        "F|失败",
        "I|忽略处理",
        "P|未处理(binlog)",
        "E|失败(binlog)",
})
public enum DataReconTypeEnum {
    U,
    S,
    F,
    I,
    P,
    E
    ;

    public static List<String> fetchReconTypeList(){
        return Arrays.asList(DataReconTypeEnum.U.name(), DataReconTypeEnum.F.name());
    }

    public static List<String> fetchBinlogReconTypeList(){
        return Arrays.asList(DataReconTypeEnum.P.name(), DataReconTypeEnum.E.name());
    }
}
