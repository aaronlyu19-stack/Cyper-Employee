package cn.caijiajia.accountingoperation.bo.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * excel提交结果配置
 * </pre>
 * Created by maxinyu on 2022-05-06.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TagSubmitResultConfig {

    /**
     * 废弃
     * 需要by资方展示金额的标签映射
     */
    Map<String, String> shouwBankMap = new HashMap<String, String>(){
        {
            put(TagGroupEnum.PROCESS.name(), TagTypeEnum.PRE_SOLD.name());
            put(TagGroupEnum.HANDLE.name(), TagTypeEnum.SOLD.name());
            put(TagGroupEnum.OUT_TABLE.name(), TagTypeEnum.OUT_TABLE.name());
        }
    };

    /**
     * 需要by资方展示金额的标签映射
     */
    Map<String, List<String>> showBanksMap = new HashMap<String, List<String>>(){
        {
            put(TagGroupEnum.PROCESS.name(), Lists.newArrayList(TagTypeEnum.PRE_SOLD.name(), TagTypeEnum.LITIGATION.name()));
            put(TagGroupEnum.HANDLE.name(), Lists.newArrayList(TagTypeEnum.SOLD.name()));
            put(TagGroupEnum.OUT_TABLE.name(), Lists.newArrayList(TagTypeEnum.OUT_TABLE.name()));
        }
    };

    /**
     * 获取表，复打标确认依据
     */
    String confirmTagDesc = Constants.OBTAIN_TAG_EXIST_CONFIRM;

    /**
     * 是否打印缓存日志
     */
    boolean isCachelog = true;

    /**
     * 重新校验的条数
     */
    int reValidateCount = 2000;

}
