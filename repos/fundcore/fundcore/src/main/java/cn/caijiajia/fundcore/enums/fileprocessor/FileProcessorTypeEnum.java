package cn.caijiajia.fundcore.enums.fileprocessor;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 *  @desc  ：文件加工器的类型
 *  @auth  ：majc
 *  @date  ：2023/8/17
 **/
@NoArgsConstructor
@AllArgsConstructor
public enum FileProcessorTypeEnum {

    GUA_COMPENSATORY("代偿加工数据"),
    GUA_LEND("放款加工数据"),
    ;

    private String desc;
}
