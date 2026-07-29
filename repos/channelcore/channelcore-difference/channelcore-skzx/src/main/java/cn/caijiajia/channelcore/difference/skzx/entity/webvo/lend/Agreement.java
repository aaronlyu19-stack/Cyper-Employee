package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 16:35
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Agreement implements Serializable {
    private static final long serialVersionUID = -5738262787263379653L;
    /**
     * 协议模板
     * 使用 H5 链接方式时必填，协议名称
     * 注：使用协议模板方式时此值 会被忽略，以模板的配置为准
     */
    private String agreementName;

    /**
     * H5 链接地址
     * 使用 H5 链接方式时必填
     * 智信引擎直接访问该 url;若合 作方有参数传递需求,需要拼 接在 url 上，使用 H5 链接方式 时必填
     * eg:http(s) ://www.baidu.com
     */
    private String h5url;

    /**
     * 协议模板号
     * 使用协议模板方式时必填，协 议模板号，标识一份协议，双方 线下约定好值。
     */
    private String agreementTemplateNo;

    /**
     * 协议参数
     * 使用协议模板方式时必填
     * 1. key-value 形式的协议参数 清单,用于填充对客协议 ;
     * 2. 所有协议参数都需要提供 对应的 key 值;
     * 3. key 的取值范围需要与合作 方提供协议文本一一对应 ;
     * 4. value 值暂不能提供的 key 可以提供空字符串占位 ;
     * 5. 智信 引擎直接使用 value 值, 日期/金额等涉及格式的参 数需要合作方按己方要求做好 格式化之后提供,所以 比较建 议提供字符串形式的 value 值.
     */
    private String params;
}
