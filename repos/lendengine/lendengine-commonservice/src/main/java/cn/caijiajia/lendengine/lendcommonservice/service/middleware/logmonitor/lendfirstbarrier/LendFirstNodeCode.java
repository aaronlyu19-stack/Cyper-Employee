package cn.caijiajia.lendengine.lendcommonservice.service.middleware.logmonitor.lendfirstbarrier;

import cn.caijiajia.tradecommon.logmonitor.base.IStepNodeCode;

/**
 * @Auther: houjun
 * @Date: 2021/8/16 上午11:10
 * @Description:
 */
public enum LendFirstNodeCode implements IStepNodeCode {
    lendengine_lendMatch_start("lendFirstStep", 10000, "借款第一步初始节点", "START"),
    lendengine_lendMatch_queryLimit_barrier("lendFirstStep", 11000, "额度账户不存在或者可用额度小于等于0", "BARRIERED"),
    lendengine_lendMatch_riskBizBlock_barrier("lendFirstStep", 11100, "风险强制阻断拦截", "BARRIERED"),
    lendengine_lendMatch_lendRoute_barrier("lendFirstStep", 11200, "路由拦截,无路由资方", "BARRIERED"),
    lendengine_lendMatch_limitCheck_barrier("lendFirstStep", 11300, "可用额度检查", "BARRIERED"),
    lendengine_lendMatch_unknown("lendFirstStep", 11900, "未知节点(外部服务接口异常)", "BARRIERED"),
    lendengine_lendMatch_end("lendFirstStep", 12000, "借款第一步结束节点", "END");


    private String group;
    private Integer stepNodeNo;
    private String nodeDesc;
    private String nodeType;

    private LendFirstNodeCode(String group, Integer stepNodeNo, String nodeDesc, String nodeType) {
        this.group = group;
        this.stepNodeNo = stepNodeNo;
        this.nodeDesc = nodeDesc;
        this.nodeType = nodeType;
    }


    @Override
    public String getStepGroup() {
        return group;
    }

    @Override
    public String getStepNodeCode() {
        return this.name();
    }

    @Override
    public Integer getStepNodeNo() {
        return stepNodeNo;
    }

    @Override
    public String getStepNodeType() {
        return nodeType;
    }

    @Override
    public String getStepNodeDesc() {
        return nodeDesc;
    }
}
