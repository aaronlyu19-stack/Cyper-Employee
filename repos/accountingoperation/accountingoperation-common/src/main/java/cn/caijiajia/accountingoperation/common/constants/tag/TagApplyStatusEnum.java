package cn.caijiajia.accountingoperation.common.constants.tag;

import cn.caijiajia.accountingoperation.common.constants.IEnum;
import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


/**
 * 打标请求状态枚举
 */
public enum TagApplyStatusEnum implements IEnum<String> {

    INIT("INIT", "初始化"),
    PROCESSING("PROCESSING", "处理中"),
    SUCCESS("SUCCESS", "成功"),
    FAILURE("FAILURE", "失败"),
    ;

    TagApplyStatusEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    private final String value;
    private final String desc;



    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    public String getDesc() {
        return desc;
    }

    @Override
    public String getValue() {
        return value;
    }

    /**
     * 匹配
     * @param value value
     * @return 结果
     */
    @Override
    public boolean matches(String value) {
        if (null == value) {
            return false;
        }
        return Objects.equals(value, getValue());
    }

    /**
     * 匹配
     * @param valueBean valueBean
     * @return 结果
     */
    @Override
    public boolean matches(IEnum<String> valueBean) {
        if (null == valueBean) {
            return false;
        }
        return matches(valueBean.getValue());
    }

    private static Map<String, TagApplyStatusEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(TagApplyStatusEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    /**
     * 根据业务类型获取枚举
     * @param accountBusinessCode 账户业务类型
     * @return TagApplyStatusEnum
     */
    public static TagApplyStatusEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }

    /**
     * 转换为打标批次明细状态
     * @return 打标批次明细状态
     */
    public TagBatchDetailStatusEnum transferToTagBatchDetailStatusEnum() {
        switch (this) {
            case INIT:
            case PROCESSING:
                return TagBatchDetailStatusEnum.INIT;
            case SUCCESS:
                return TagBatchDetailStatusEnum.DONE;
            case FAILURE:
                return TagBatchDetailStatusEnum.FAILED;
        }
        return null;
    }

    /**
     * 根据打标批次明细状态转换成打标申请状态
     * @param tagBatchDetailStatusEnum tagBatchDetailStatusEnum
     * @return TagApplyStatusEnum
     */
    public static TagApplyStatusEnum fromTagBatchDetailStatusEnum(TagBatchDetailStatusEnum tagBatchDetailStatusEnum) {
        switch (tagBatchDetailStatusEnum) {
            case INIT:
                return TagApplyStatusEnum.PROCESSING;
            case DONE:
                return TagApplyStatusEnum.SUCCESS;
            case FAILED:
                return TagApplyStatusEnum.FAILURE;
        }
        return TagApplyStatusEnum.FAILURE;
    }
}
