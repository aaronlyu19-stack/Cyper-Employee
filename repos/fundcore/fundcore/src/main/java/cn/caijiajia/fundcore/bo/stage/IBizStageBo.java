package cn.caijiajia.fundcore.bo.stage;

import cn.caijiajia.fundcore.enums.BizStageEnum;

/**
 * 当前业务执行阶段
 *
 * @Author wangjingyuan
 * @Date 2019-07-17 15:36
 * @Version 1.0
 **/
public interface IBizStageBo {

    /**
     * 获取业务当前阶段
     *
     * @return
     */
    default BizStageEnum getCurStage() {
        return null;
    }

    /**
     * 设置业务当前阶段
     *
     * @param stage
     */
    default void setCurStage(BizStageEnum stage) {

    }

}
