package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * 渠道拦截配置
 *
 * @author: 黄昊
 * @date: 2026/3/12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChannelInterceptConfBo {

    /**
     * 是否启用渠道拦截
     */
    private Boolean enabled;

    /**
     * 需要拦截的渠道列表
     */
    private List<String> interceptChannels;

    /**
     * 拦截弹窗信息
     */
    private ToastInfo toastInfo;

    /**
     * 账户类型
     */
    private List<String> accountTypes = Lists.newArrayList();
}
