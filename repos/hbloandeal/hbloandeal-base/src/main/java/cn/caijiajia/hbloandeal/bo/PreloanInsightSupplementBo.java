package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo
 * @BelongsProject: hbloandeal
 * @Description：预借款洞察补件对客户信息（这个对象后续可能有业务字段，不与配置对象公用同一个对象）
 * @date 2/13/23 2:00 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreloanInsightSupplementBo {

    /**
     * 唯一补件流水号
     */
    private String uniqueId;

    /**
     * 补件列表tab 标题
     */
    private String title;

    /**
     * 补件列表tab 提示文案
     */
    private String tips;

    /**
     * 补件列表tab 小图标url
     */
    private String iconUrl;

    /**
     * 补件列表tab 按钮名称
     */
    private String buttonName;

    /**
     * 补件列表tab 按钮是否可用
     */
    private Boolean buttonAvailable = false;

    /**
     * 补件列表tab 按钮点击弹窗信息
     */
    private PreloanInsightSupplementCofBo.PopUpInfo popUpInfo;
}
