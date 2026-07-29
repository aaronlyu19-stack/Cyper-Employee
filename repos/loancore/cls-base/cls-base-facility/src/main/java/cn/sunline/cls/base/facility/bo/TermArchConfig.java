package cn.sunline.cls.base.facility.bo;

import com.google.common.collect.Lists;

import java.util.List;

/**
 * <pre>
 * 分期归档配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/2/4
 */
public class TermArchConfig {

    /**
     * 订单归档开关
     */
    private Boolean loanArchSwitch = false;
    /**
     * 分期归档开关
     */
    private Boolean termArchSwitch = false;

    /**
     * 归档批次号
     */
    private String batNo;
    /**
     * uid灰度前缀
     */
    private List<String> archGrayUidPrefix = Lists.newArrayList();

    public Boolean getTermArchSwitch() {
        return termArchSwitch;
    }

    public void setTermArchSwitch(Boolean termArchSwitch) {
        this.termArchSwitch = termArchSwitch;
    }

    public String getBatNo() {
        return batNo;
    }

    public void setBatNo(String batNo) {
        this.batNo = batNo;
    }

    public Boolean getLoanArchSwitch() {
        return loanArchSwitch;
    }

    public void setLoanArchSwitch(Boolean loanArchSwitch) {
        this.loanArchSwitch = loanArchSwitch;
    }

    public List<String> getArchGrayUidPrefix() {
        return archGrayUidPrefix;
    }

    public void setArchGrayUidPrefix(List<String> archGrayUidPrefix) {
        this.archGrayUidPrefix = archGrayUidPrefix;
    }
}
