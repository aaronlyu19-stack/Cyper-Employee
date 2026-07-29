package cn.caijiajia.lendengine.common.constant;

import cn.caijiajia.fundconfig.common.workshop.constant.CutLineBackupModelEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 资方放款模式
 *
 * @author huanghao
 */
@Slf4j
public enum FundLendModeEnum {
    CUT_LINE_MODE("断直连模式"),
    CUT_LINE_MODE_UNION("断直连联保模式"),
    NORMAL("正常放款模式");

    private String desc;

    FundLendModeEnum(String desc) {
        this.desc = desc;
    }

    /**
     * 将资金配置中心获取到的mode转换当前modevalue
     *
     * @param cutLineBackupModel
     * @return
     */
    public static String transferMode(String cutLineBackupModel) {
        CutLineBackupModelEnum cutLineBackupModelEnum = EnumUtils.getEnum(CutLineBackupModelEnum.class, cutLineBackupModel);
        String fundLendMode = NORMAL.name();
        switch (cutLineBackupModelEnum) {
            case PUDAO:
                fundLendMode = CUT_LINE_MODE.name();
                break;
            case ORIGINAL:
                fundLendMode = NORMAL.name();
                break;
            case UNION_GUARANTEE:
                fundLendMode = CUT_LINE_MODE_UNION.name();
                break;
            default:
                break;
        }
        return fundLendMode;
    }

    public String getDesc() {
        return desc;
    }

    public static String formatTags(String sourceTags) {
        if (StringUtils.isBlank(sourceTags)) {
            return null;
        }
        List<String> validTags = new ArrayList<>();
        String[] split = sourceTags.split(",");
        for (String tag : split) {
            try {
                validTags.add(valueOf(tag).name());
            } catch (Exception e) {
                log.warn("资金包的标签异常,标签为:{}", sourceTags);
            }
        }
        return String.join(",", validTags);
    }
}
