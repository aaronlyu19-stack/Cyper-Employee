package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateConfigBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateUploadBo;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateUploadAndSaveFileResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.RecreateUploadRecord;
import cn.caijiajia.accountingoperation.excel.ExcelService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class RecreateUploadService {
    @Autowired
    private Configs configs;
    @Autowired
    private ExcelService excelService;
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;
    @Autowired
    private RecreateValidateService recreateValidateService;
    @Autowired
    private RecreateMapperProxy mapperProxy;

    public RecreateUploadAndSaveFileResp upload(String batchNo, InputStream fileStream, String updateBy) {
        RecreateConfigBo configBo = configs.getRecreateConfigBo();
        List<RecreateUploadBo> uploadBos = excelService.readExcel(fileStream, RecreateUploadBo.class, configBo.getUploadMaxRow(),false);
        if (CollectionUtils.isEmpty(uploadBos)) {
            return null;
        }
        recreateValidateService.validateDuplicate(uploadBos);
        uploadBos.forEach(it -> {
            it.setBatchNo(batchNo);
            it.setUpdatedBy(updateBy);
        });
        List<List<RecreateUploadBo>> partition = Lists.partition(uploadBos, configBo.getUploadAsyncCount());
        partition.forEach(it -> submitTask(it));
        return mapperProxy.queryUploadResult(batchNo);
    }




    public RecreateUploadAndSaveFileResp getUploadResult(String batchNo) {
        return mapperProxy.queryUploadResult(batchNo);
    }

    public void submitTask(List<RecreateUploadBo> uploadBos) {
        try {

            List<CompletableFuture<Boolean>> futures = Lists.newArrayList();
            for (final RecreateUploadBo uploadBo : uploadBos) {
                futures.add(CompletableFuture.supplyAsync(() -> submitTask(uploadBo), taskExecutor));
            }
            CompletableFuture.allOf(futures.stream().toArray(CompletableFuture<?>[]::new)).get();
        } catch (Exception ex) {
            log.error("Validate recreate order error", ex);
        }
    }

    private boolean submitTask(RecreateUploadBo uploadBo) {
        try {
            recreateValidateService.validateAndSave(uploadBo);
        } catch (Exception ex) {
            log.error("Validate recreate order error {}", uploadBo.getDockingOrderNo(), ex);
        }
        return true;
    }
}
