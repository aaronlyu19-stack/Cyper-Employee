package cn.sunline.cls.base.facility.bo;

import com.google.common.collect.Lists;

import java.util.List;

/**
 * <pre>
 * 分期归档灰度配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/2/3
 */
public class TermArchGrayConfig {

    /**
     * 灰度开关
     */
    private Boolean termArchGraySwitch = false;

    /**
     * uid灰度前缀
     */
    private List<String> termArchGrayUidPrefix = Lists.newArrayList();

    public Boolean getTermArchGraySwitch() {
        return termArchGraySwitch;
    }

    public void setTermArchGraySwitch(Boolean termArchGraySwitch) {
        this.termArchGraySwitch = termArchGraySwitch;
    }

    public List<String> getTermArchGrayUidPrefix() {
        return termArchGrayUidPrefix;
    }

    public void setTermArchGrayUidPrefix(List<String> termArchGrayUidPrefix) {
        this.termArchGrayUidPrefix = termArchGrayUidPrefix;
    }
}
