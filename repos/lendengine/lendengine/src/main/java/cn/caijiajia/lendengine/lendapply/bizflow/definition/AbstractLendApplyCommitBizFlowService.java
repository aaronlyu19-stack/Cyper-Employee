package cn.caijiajia.lendengine.lendapply.bizflow.definition;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.producer.FacadeMonitorProducer;
import cn.caijiajia.lendengine.producer.LendengineEventProducer;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
public abstract class AbstractLendApplyCommitBizFlowService extends AbstractLendApplyCommonBizFlowService<LendApplyCommitContext> {

    @Autowired
    protected LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    protected ProductConfigProvider productConfigProvider;

    @Autowired
    protected LendApplyProxyRepository lendApplyProxyRepository;

    @Autowired
    protected FacadeLendApplyRepository facadeLendApplyRepository;

    @Autowired
    protected FacadeMonitorProducer facadeMonitorProducer;

    @Autowired
    protected BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Autowired
    protected LendengineEventProducer lendengineEventProducer;

}
