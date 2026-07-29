package cn.caijiajia.channelcoreapi.domain.access;

import cn.caijiajia.channelcoreapi.domain.fundcore.BankAccessBO;
import lombok.Getter;
import lombok.Setter;

/**
 * @author 黄士民
 * @date 2025/1/9 15:37
 */
@Getter
@Setter
public class LightAccessBO {
    /**
     * 轻资产资方
     **/
    private String lightBank;

    /**
     * 撞库结果
     **/
    private BankAccessBO bankAccessBO;

    /**
     * 请求耗时
     **/
    private Long costTime = 1L;
}
