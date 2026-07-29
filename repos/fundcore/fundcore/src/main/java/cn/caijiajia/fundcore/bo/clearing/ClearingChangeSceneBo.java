package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author MJC
 * @create 2021/11/18
 * @desc 二清变更场景Bo
 **/
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClearingChangeSceneBo {

    /**
     * 场景
     */
    private ClearingChangeSceneEnum changeSceneEnum;

    /**
     *
     */
    private boolean disableSettle = false;

    /**
     * 场景发生的业务时间
     */
    private Date changeSceneTime;

}
