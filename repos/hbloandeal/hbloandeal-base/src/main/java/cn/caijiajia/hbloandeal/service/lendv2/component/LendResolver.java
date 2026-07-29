package cn.caijiajia.hbloandeal.service.lendv2.component;

/**
 * LendResolver - resolver
 * 借款流程，单一步骤逻辑抽象，每一个实现类完成单一职责的处理任务；
 *
 * @author: huang_jiangling
 * @date: 2019/11/6
 **/
public interface LendResolver<Req, Resp> {

    /**
     * 处理借款流程中的单一任务；
     *
     * @param req 请求入参
     * @return 请求响应
     */
    Resp resolveLendProcess(Req req);
}
