package cn.caijiajia.fundcore.service.fundcore.repay.check.handler;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.enums.repay.RepayCheckSceneTypeEnum;

/**
 *
 * @author huangshimin
 * @date 2024/2/20
 */
public interface IFundConfigRepayChecks {

    /**
     * 判断当前的还款，符合哪一个场景
     * @param repayTransBo
     * @param context
     * @return
     */
    boolean support(RepayTransBo repayTransBo, RepayCheckContext context);

    /**
     * 控制下属实现类是否生效，默认生效
     * @param repayTransBo
     * @return
     */
    boolean isEnable(RepayTransBo repayTransBo);

    /**
     * 开始走校验逻辑
     * @param repayTransBo
     * @param context
     */
    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context);

    /**
     * 线上还款类型枚举
     *
     * @return
     */
    RepayCheckSceneTypeEnum handlerType();

}
