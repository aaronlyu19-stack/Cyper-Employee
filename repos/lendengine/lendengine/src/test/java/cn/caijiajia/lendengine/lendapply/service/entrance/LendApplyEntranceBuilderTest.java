package cn.caijiajia.lendengine.lendapply.service.entrance;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.BlockSceneOutput;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.dto.EntranceExceptionTraceDto;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;

public class LendApplyEntranceBuilderTest {

    final String ERROR_MSG = "{\"withdrawAmtLimit\":10000}";
    private LendApplyEntranceBuilder lendApplyEntranceBuilder;

    @Test
    public void testParseBlockSceneOutput() {
        BlockSceneOutput blockSceneOutput = new BlockSceneOutput();
        blockSceneOutput.setInvalid(true);
        BlockScenePayload blockScenePayload = new BlockScenePayload();
        blockScenePayload.setErrorCode(ErrorRspCode.LEND_LIMIT_TRANSFINITE.getCode());
        blockScenePayload.setErrorMessage(ERROR_MSG);
        blockSceneOutput.setBlockScenePayload(blockScenePayload);
        EntranceExceptionTraceDto exceptionTraceDto = new EntranceExceptionTraceDto();
        try {
            LendApplyEntranceBuilder.parseBlockSceneOutput(blockSceneOutput, exceptionTraceDto);
            assert (false);
        } catch (Exception e) {
            assert (e instanceof CjjClientException
                    && ((CjjClientException) e).getCode() == ErrorRspCode.LEND_LIMIT_TRANSFINITE.getCode()
                    && ERROR_MSG.equals(e.getMessage()));
        }
    }
}