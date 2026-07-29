package cn.caijiajia.lendengine.lendapply.bizflow.definition;

import cn.caijiajia.lendengine.lendapply.bizflow.process.base.BfLendApplyPlaceholderModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.BfLendApplyDataAssembleDefaultModule;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.core.annotation.AnnotationUtils;

/**
 * @author limingliang
 */
public class AbstractLendApplyCommonBizFlowServiceTest {

    @Test
    public void testFindAnnotation() {
        BizFlowModule annotation1 = AnnotationUtils.findAnnotation(BfLendApplyPlaceholderModule.class, BizFlowModule.class);
        BizFlowModule annotation2 = AnnotationUtils.findAnnotation(BfLendApplyDataAssembleDefaultModule.class, BizFlowModule.class);
        Assert.assertNotNull(annotation1);
        Assert.assertEquals(annotation1.value(), annotation1.name());
        Assert.assertNotNull(annotation2);
        Assert.assertEquals(annotation2.value(), annotation2.name());
    }
}