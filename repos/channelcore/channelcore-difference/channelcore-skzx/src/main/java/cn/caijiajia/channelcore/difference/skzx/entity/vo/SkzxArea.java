package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 * 360数科智信授信地域信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/8
 */
@Getter
@Setter
public class SkzxArea implements Serializable {

    private static final long serialVersionUID = -2405998692812783512L;
    /**
     * 区域代码
     */
    public String code;
    /**
     * 简称
     */
    public String abbreviation;
    /**
     * 名称
     */
    public String name;
    /**
     * 区域等级
     */
    public String level;
    /**
     * 上级区域代码
     */
    public String pCode;
    /**
     * 下级区域列表
     */
    public List<SkzxArea> cAreas = new ArrayList<>();
}
