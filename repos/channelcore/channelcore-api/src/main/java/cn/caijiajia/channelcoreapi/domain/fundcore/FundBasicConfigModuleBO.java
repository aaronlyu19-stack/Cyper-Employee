package cn.caijiajia.channelcoreapi.domain.fundcore;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 资金基础配置区
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class FundBasicConfigModuleBO {
    /**
     * 支持渠道
     */
    private List<String> supportChannels;
}
