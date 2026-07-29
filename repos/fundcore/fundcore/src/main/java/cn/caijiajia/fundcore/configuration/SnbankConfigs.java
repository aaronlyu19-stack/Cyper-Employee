package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

import java.util.List;

/**
 * @author liuchenglong
 * @date 2022/05/31/14:01
 */
@Getter
@AppConf
public class SnbankConfigs {

    /**
     * 是否拆分还款，未配置默认false
     */
    @ConfElement(name = "snbank_repair_stage_plan_id")
    private List<Integer> snbankStagePlanIds;
}
