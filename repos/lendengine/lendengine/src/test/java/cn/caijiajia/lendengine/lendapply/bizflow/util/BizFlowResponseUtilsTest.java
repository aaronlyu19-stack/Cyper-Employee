package cn.caijiajia.lendengine.lendapply.bizflow.util;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class BizFlowResponseUtilsTest {

    @Test
    public void testAssembleSceneForBlock() {
        LendApplyContext context = new LendApplyContext();
        BizFlowResponseUtils.assembleSceneForBlock(context, new CjjClientException(0, "单元测试用"));
        BizFlowResponseUtils.assembleSceneForBlock(context, new RuntimeException("单元测试用"));
        BizFlowResponseUtils.assembleSceneForBlock(context, new BlockScenePayload());
        Assert.assertTrue("单元测试用", context.getBlockSceneOutput().getInvalid());
    }
}
