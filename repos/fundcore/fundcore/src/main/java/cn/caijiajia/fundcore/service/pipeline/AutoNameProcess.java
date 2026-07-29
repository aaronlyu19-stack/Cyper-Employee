package cn.caijiajia.fundcore.service.pipeline;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

public abstract class AutoNameProcess<T> extends BaseBizFlowProcess<T> implements BeanNameAware {
    private String name = this.getClass().getSimpleName();

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;
    @Autowired
    protected FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public String getName() {
        return name;
    }

    protected ProcessResult next() {
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    protected ProcessResult pause() {
        return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
    }

    /**
     * 暂停
     *
     * @param msg
     * @return
     */
    protected ProcessResult pause(String msg) {
        return createPausedProcessResult(msg);
    }

    @Override
    public void setBeanName(String name) {
        this.name = name;
    }

    @Override
    protected void preProcess(ProcessContext<T> context) {
        super.preProcess(context);

        try {
            Object processObj = context.getFacts().getOrDefault("processNameList", new ArrayList<>());
            if (processObj instanceof List) {
                List<Map<String, String>> processNameList = (List<Map<String, String>>) processObj;
                if (processNameList.stream().noneMatch(i -> i.containsKey(getName()))) {
                    Map<String, String> map = new HashMap<>();
                    map.putIfAbsent(getName(), DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
                    processNameList.add(map);
                    context.getFacts().putIfAbsent("processNameList", processNameList);
                }
            }
        } catch (Exception e) {

        }


        context.getFacts().putIfAbsent(getName(), DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));


    }
}
