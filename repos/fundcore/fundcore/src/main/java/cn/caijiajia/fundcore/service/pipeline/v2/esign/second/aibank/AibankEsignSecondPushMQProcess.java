package cn.caijiajia.fundcore.service.pipeline.v2.esign.second.aibank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.AibankESignRechargeService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * aibank esign二次回签
 *
 * @Author wangjingyuan
 * @Date 2019-06-26 11:33
 * @Version 1.0
 **/
@Slf4j
@Service
public class AibankEsignSecondPushMQProcess extends AutoNameProcess<FileTransferBo> {

    private static final int NUM_PER_PAGE = 1000;

    @Autowired
    private AibankESignRechargeService aibankESignRechargeService;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo esignRechargeBo) {
        // 当前页码
        int curPage = esignRechargeBo.getCurPage() == 0 ? 1 : esignRechargeBo.getCurPage();
        try {
            String bank = esignRechargeBo.getBank();
            Date execDate = esignRechargeBo.getExecDate();
            Tuple<Boolean, List<String>> orderNoTuple = fileGenAndTransferFactory.getSupportService(FileGenTypeEnum.CONTRACTRECHARGE)
                    .getGenInfos(bank, execDate, curPage, NUM_PER_PAGE);
            List<String> orderNos = orderNoTuple.getRight();
            // 根据分页来判断是否继续
            if (orderNos != null && orderNos.size() > 0) {
                int numCurPage = orderNos.size();
                long successNm = orderNos.stream().filter(orderNo -> {
                    boolean isRechargeOk = aibankESignRechargeService.recharge(orderNo, esignRechargeBo.getBank(), esignRechargeBo.getExecDate());
                    return isRechargeOk;
                }).count();

                log.info("百信协议回灌,日期:{},当前页:{},应回灌数:{},实际回灌数:{}",
                        DateUtils.dateToString(esignRechargeBo.getExecDate(), DateStyle.YYYYMMDD), curPage, numCurPage, successNm);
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
            log.warn("生成文件内容失败", e);
            return createPausedProcessResult("生成文件内容失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
