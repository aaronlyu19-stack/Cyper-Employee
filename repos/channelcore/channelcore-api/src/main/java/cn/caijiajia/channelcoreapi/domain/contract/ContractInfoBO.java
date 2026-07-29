package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 查询协议列表的时候，返回的BO
 * @author 黄士民
 * @date 2025/2/28 16:02
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractInfoBO {

    /**
     * 协议code
     * 部分渠道可能只需要这个code，展示列表他们自己做，真正预览的时候传这个code
     * 如果是合并协议，返回合并后的code
     */
    private String contractTemplateCode;

    /**
     * 协议标题
     */
    private String title;

    /**
     * 协议地址
     */
    private String url;

    /**
     * 是否强弹
     */
    private Indicator forcePopup;

    /**
     * 强弹时间（单位：秒）
     */
    private int popupTime;

    /**
     * 是否默认勾选
     */
    private Indicator defaultSelect;

    /**
     * 是否显示勾选框
     */
    private Indicator showSelect;
}
