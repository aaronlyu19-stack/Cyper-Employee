package cn.caijiajia.repayfront.service;

import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 置灰校验模式相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
public interface IGrayCheckModeService {


    /**
     * 还款置灰校验模式
     *
     * @return
     */
    String checkMode();

    /**
     * 按模式重新构建待校验订单
     *
     * @param repayOrderVo
     * @param stagePlanDomGroup
     * @return
     */
    RepayOrderVo buildRepayOrderByMode(RepayOrderVo repayOrderVo, Map<String, List<StagePlanDom>> stagePlanDomGroup);
}
