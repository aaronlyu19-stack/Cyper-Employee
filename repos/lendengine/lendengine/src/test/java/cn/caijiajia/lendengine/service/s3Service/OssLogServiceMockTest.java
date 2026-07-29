package cn.caijiajia.lendengine.service.s3Service;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.OssLogBO;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.domain.TOssLog;
import cn.caijiajia.lendengine.mapper.TOssLogMapper;
import cn.caijiajia.lendengine.service.impl.s3Service.OssLogPagingCon;
import cn.caijiajia.lendengine.service.impl.s3Service.OssLogServiceImpl;
import cn.caijiajia.lendengine.service.s3service.OssLogService;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.List;

/**
 * @author handian
 * @Date 2022/5/30 15:29
 * @Description:
 */
public class OssLogServiceMockTest extends BaseMockTest {

    @InjectMocks
    private OssLogServiceImpl ossLogService;

    @Mock
    private TOssLogMapper tOssLogMapper;

    @Test
    public void test() {
        OssLogPagingCon con = OssLogPagingCon.builder().uid("abc").build();
        List<TOssLog> ossLogs = Lists.newArrayList();
        for (int i = 0; i < 5; i++) {
            TOssLog log = new TOssLog();
            log.setId(Long.valueOf(i));
            log.setBizType(BizTypeCode.CASH.name());
            ossLogs.add(log);
        }
        Mockito.when(tOssLogMapper.selectPageInfo(Mockito.any())).thenReturn(ossLogs);
        PagingResult<OssLogBO> ossLogPageInfo = ossLogService.getOssLogPageInfo(con);
        Assert.assertNotNull(ossLogPageInfo);
    }
}
