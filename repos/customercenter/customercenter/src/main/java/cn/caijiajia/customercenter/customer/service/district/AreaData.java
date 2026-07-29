package cn.caijiajia.customercenter.customer.service.district;

import lombok.Data;

import java.util.*;

/**
 * 省市区基类
 *
 * @author 黄士民
 * @date 2024/5/14 10:49
 */
@Data
public abstract class AreaData implements Comparable<AreaData> {


    private String parentCode;

    private String code;

    private String district;

    /**
     * 省市区的名称，可能有过变动，存储变更的所有名称
     */
    private List<String> otherNames = new LinkedList<>();

    /**
     * 有两个含义
     * 1 省下属的城市的编码
     * 2 市下属的县区的编码
     */
    private List<? super AreaData> children = new ArrayList<>();

    private int version = 0;

    /**
     * 年份
     */
    private int year;

    public AreaData() {
    }

    public AreaData getParent() {
        return null;
    }


    public String getParentName() {
        AreaData parent = getParent();
        if (Objects.isNull(parent)) {
            return null;
        }
        return parent.getDistrict();
    }

    /**
     * 排序
     *
     * @param areaData
     * @return
     */
    @Override
    public int compareTo(AreaData areaData) {
        return this.getVersion() - areaData.getVersion();
    }

    public <T extends AreaData> void addChild(T area) {
        this.children.add(area);
    }

    public List<? extends AreaData> getChildren() {
        return (List<? extends AreaData>) children;
    }
    
}