package cn.caijiajia.fundcore.bo.obtaindata;

import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.Map;

/**
 * Sparkling 策略获取请求业务流入参
 *
 * @author liuchenglong
 * @date 2021/12/31 下午5:07
 */
@Accessors(chain = true)
@RequiredArgsConstructor(staticName = "build")
@Data
public class SparklingStrategyTransBo {

    /**
     * 资方字段
     */
    @NotBlank
    @NotEmpty
    private String bank;

    /**
     * 业务流水ID
     */
    private String transSerial;

    /**
     * 当前处理的业务
     */
    private BizSupportEnum bizSupport;

    /**
     * 数据输入项，与远程决策有关
     */
    Map<String, Object> facts;

    /**
     * sparkling策略返回
     */
    private SparklingStrategyOutBo sparklingStrategyOutBo;
}
