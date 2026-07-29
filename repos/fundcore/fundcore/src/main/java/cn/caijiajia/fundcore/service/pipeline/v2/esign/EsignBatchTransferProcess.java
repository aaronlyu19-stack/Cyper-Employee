package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferCompositeService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.FileTransferNodeUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 批量合同上传
 *
 * @Author wangjingyuan
 * @Date 2019-07-12 14:02
 * @Version 1.0
 **/
@Slf4j
@Service
public class EsignBatchTransferProcess extends AutoNameProcess<FileTransferBo> {

    private static final int NUM_PER_PAGE = 20;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private ESignTransferCompositeService eSignTransferCompositeService;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo esignRechargeBo) {
        // 当前页码
        int curPage = esignRechargeBo.getCurPage() == 0 ? 1 : esignRechargeBo.getCurPage();
        try {
            String bank = esignRechargeBo.getBank();
            Date execDate = esignRechargeBo.getExecDate();
            Tuple<Boolean, List<String>> orderNoTuple = fileGenAndTransferFactory.getSupportService(FileGenTypeEnum.CONTRACTUPLOAD)
                    .getGenInfos(bank, execDate, curPage, NUM_PER_PAGE);
            List<String> orderNos = orderNoTuple.getRight();
            // 根据分页来判断是否继续
            if (!CollectionUtils.isEmpty(orderNos)) {
                List<FileTransferNode> nodes = orderNos.stream()
                        .map(orderNo -> {
                            // 针对参数做兼容
                            LendForm lendForm = LendForm.builder().stageOrderNo(orderNo).build();
                            LendTransBo lendTransBo = LendTransBo.builder().bank(DbKeyThreadlocalStore.getBankThreadLocal())
                                    .lendForm(lendForm).build();
                            FileTransferNode transferNode = eSignTransferCompositeService.transfer(lendTransBo);
                            return transferNode;
                        })
                        .filter(transferNode -> transferNode != null)
                        .collect(toList());
                if (CollectionUtils.isEmpty(nodes) || nodes.size() != orderNos.size()) {
                    return createPausedProcessResult(String.format("第%s页传输未完成，等待重试", curPage));
                }

                FileTransferNode headNode = FileTransferNodeUtils.joinNodes(nodes);
                FileTransferBo bo = FileTransferBo.builder().bank(bank).first(headNode).build();
                String bizSerial = "BATCH" + sequenceUtil.getSequenceValue();
                String bsKey = configs.getContractUploadBsKey().get(bank);
                bizFlowFactory.runBizFlow(bank, bsKey, bizSerial, Maps.newHashMap(), bo);
            }

            // true则为最后查询页
            if (orderNoTuple.getLeft()) {
                context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.NO);
            } else {
                // 当前页处理完成，查询下一页
                esignRechargeBo.setCurPage(curPage + 1);
                context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.YES);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("批量传输文件失败", e);
            return createPausedProcessResult("批量传输文件失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
