package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.ContractRechargeEnum;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 资方协议回灌
 *
 * @Author wangjingyuan
 * @Date 2022-01-13 11:36
 * @Version 1.0
 **/
@Slf4j
@Service
public class ContractRechargeToEsignProcess extends AutoNameProcess<FileTransferBo> {

    private static final int NUM_PER_PAGE = 200;

    @Autowired
    private ContractRechargeToEsignService contractRechargeToEsignService;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo esignRechargeBo) {
        // 当前页码
        int curPage = esignRechargeBo.getCurPage() == 0 ? 1 : esignRechargeBo.getCurPage();
        if (esignRechargeBo.getCurPage() == 0) {
            esignRechargeBo.setRetryPage(0);
        }
        try {
            String bank = esignRechargeBo.getBank();
            if(CollectionUtils.isNotEmpty(esignRechargeBo.getOrderList())){
                long successNm = esignRechargeBo.getOrderList().stream().filter(orderNo ->{
                    boolean isRechargeOk = contractRechargeToEsignService.rechargeContract(orderNo, esignRechargeBo.getBank(), esignRechargeBo.getExecDate(), ContractRechargeEnum.RECHARGE_BY_DIF.getCode());
                    return isRechargeOk;
                }).count();
                log.info("ContractRechargeToEsignProcess-根据订单号回灌,bank={},successNm={}",new Object[]{bank,successNm});
            }else{
                Date execDate = esignRechargeBo.getExecDate();
                Tuple<Boolean, List<String>> orderNoTuple = fileGenAndTransferFactory.getSupportService(FileGenTypeEnum.CONTRACTRECHARGE)
                        .getGenInfos(bank, execDate, curPage, NUM_PER_PAGE);
                List<String> orderNos = orderNoTuple.getRight();
                // 根据分页来判断是否继续
                if (orderNos != null && orderNos.size() > 0) {
                    int numCurPage = orderNos.size();
                    long successNm = orderNos.stream().filter(orderNo -> {
                        boolean isRechargeOk = contractRechargeToEsignService.rechargeContract(orderNo, esignRechargeBo.getBank(), esignRechargeBo.getExecDate(),ContractRechargeEnum.RECHARGE_BY_DAY.getCode());
                        return isRechargeOk;
                    }).count();
                    if (numCurPage != successNm) {
                        esignRechargeBo.setRetryPage(esignRechargeBo.getRetryPage() + 1);
                    }
                }
                log.info("ContractRechargeToEsignProcess-回灌,{},curpage=,{},size=,{},left=,{},right=,{}", JSONObject.toJSONString(esignRechargeBo),curPage,
                        orderNos!=null?orderNos.size():0,orderNoTuple.getLeft(),orderNoTuple.getRight());
                // true则为最后查询页
                if (orderNoTuple.getLeft()) {
                    if (esignRechargeBo.getRetryPage() > 0) {
                        esignRechargeBo.setCurPage(0);
                        return createPausedProcessResult(String.format("第%s页传输未完成*，等待重试", esignRechargeBo.getRetryPage()),true);
                    }
                } else {
                    // 当前页处理完成，查询下一页
                    esignRechargeBo.setCurPage(curPage + 1);
                    return createPausedProcessResult(String.format("第%s页传输未完成，等待重试", curPage),true);
                }
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("生成文件内容失败", e);
            return createPausedProcessResult("生成文件内容失败",true);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
