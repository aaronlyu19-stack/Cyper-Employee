package cn.caijiajia.fundcore.service.pipeline.promote;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.PromoteTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.PromoteLimitLogService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * 提额申请入口，从S3下载文件，创建业务流走资方提额接口
 * <p>
 * Created by huangshimin on 2020-05-14.
 */
@Slf4j
@Component
public class PromoteEntranceProcess extends AutoNameProcess<FileTransferBo> {


    private static final String PROMOTE_BIZ_KEY = "fundcore_promote_limit_process";

    private static final BigDecimal LIMIT_RATE = new BigDecimal("1.8");

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private PromoteLimitLogService promoteLimitLogService;
    @Autowired
    private Configs configs;


    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> processContext, FileTransferBo fileTransferBo) {
        FileGenTypeEnum fileGenType = fileTransferBo.getFileGenType();
        FileGenAndTransferFlowService fileGenAndTransferFlowService = fileGenAndTransferFactory.getSupportService(fileGenType);
        String bank = fileTransferBo.getBank();
        try {
            // 获取文件字符串内容
            List<String> fileContent = fileGenAndTransferFlowService.getGenInfos(bank, fileTransferBo.getExecDate());
            // 解析文件内容，文件已 | 分割
            List<PromoteTransBo> promoteTransBos = parsePromoteFile(fileContent.get(0));
            List<BfFlowParam> bfFlowParams = buildPromoteLimitBizParams(promoteTransBos, bank);
            // 批量插入业务流
            bizFlowFactory.createBizFlowBatch(bfFlowParams);
        } catch (Exception e) {
            log.warn("创建提额业务流异常:", e);
            return createPausedProcessResult("创建提额业务流异常");
        }
        return createSuccessProcessResult();
    }

    /**
     *  解析提额文件
     * @param fileStr
     * @return
     */
    private List<PromoteTransBo> parsePromoteFile(String fileStr) {
        List<PromoteTransBo> promoteTransBoList = new ArrayList<>();
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                PromoteTransBo promoteTransBo = new PromoteTransBo();
                String str = scanner.nextLine();
                String[] context = str.split("\\|");
                promoteTransBo.setUid(context[0]);
                promoteTransBo.setUserName(context[1]);
                promoteTransBo.setUserMobile(context[2]);
                promoteTransBo.setIdNo(context[3]);
                promoteTransBo.setIdAddress(context[4]);
                promoteTransBo.setCurCreditLimit(Integer.valueOf(context[5]));
                int promoteLimit;
                switch (bank) {
                    case "AIBANK":
                        // 提额后的额度跟10万进行比较，取最小值
                        promoteLimit = Math.min(new BigDecimal(context[6]).intValue(), 10000000);
                        // 百信风控字段 在还呗是否有逾期30天+的记录
                        promoteTransBo.setPartnerOverdueFlag(Integer.valueOf(context[8]));
                        break;
                    case "XIANBANK":
                        // 客户额度 =max{大额贷额度、小额贷额度}
                        promoteLimit = Math.max(Integer.valueOf(context[8]), Integer.valueOf(context[9]));
                        break;
                    default:
                        // 提额后的额度 * 1.8和50000取最小的
                        promoteLimit = Math.min(new BigDecimal(context[6]).multiply(LIMIT_RATE).intValue(), 5000000);
                }
                promoteTransBo.setTarCreditLimit(promoteLimit);
                promoteTransBo.setBank(context[7]);
                promoteTransBoList.add(promoteTransBo);
            }
        } catch (Exception e) {
            log.warn("提额文件解析失败", e);
            throw new CjjServerException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }
        return promoteTransBoList;
    }

    private List<BfFlowParam> buildPromoteLimitBizParams(List<PromoteTransBo> promoteTransBos, String bank) {
        List<BfFlowParam> bfFlowParams = Lists.newArrayList();
        // 初始化大小
        ((ArrayList<BfFlowParam>) bfFlowParams).ensureCapacity(promoteTransBos.size());

        // 申请时间
        Date now = new Date();

        for (PromoteTransBo promoteTransBo : promoteTransBos) {
            // 提额申请号
            String promoteApplyNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.PROMOTE_LIMIT);
            // 组装bizSerial
            StringBuilder builder = new StringBuilder(bank.toLowerCase());
            String bizSerial = builder.append(CommonConstant.KEY_JOIN).append(promoteApplyNo).toString();
            // 构建业务流参数
            LendProcessParam lendProcessParam = new LendProcessParam();
            lendProcessParam.setApplyNo(promoteApplyNo);
            lendProcessParam.setLendApplyTime(new Date());
            LendForm lendForm = new LendForm();
            lendForm.setBizSerial(bizSerial);
            lendForm.setUid(promoteTransBo.getUid());
            lendForm.setBank(bank);
            LendTransBo lendTransBo = LendTransBo.builder()
                    .promoteTransBo(promoteTransBo)
                    .lendProcess(lendProcessParam)
                    .lendForm(lendForm)
                    .bank(bank)
                    .bizSupport(BizSupportEnum.PROMOTE_LIMIT)
                    .build();

            Map<String, Object> facts = Maps.newHashMap();
            if (Optional.ofNullable(configs.getCutLineRequestModel().get(CutLineConstant.CUT_LINE_INCREASE_APPLY)).orElse(Lists.newArrayList()).contains(bank)) {
                facts.put("cutLineMode", YesNoEnum.YES.name());
            }

            BfFlowParam param = BfFlowParam.builder()
                    .bsKey(PROMOTE_BIZ_KEY)
                    .bizSerial(bizSerial)
                    .bo(lendTransBo).facts(facts)
                    .build();
             // 插入提额记录表
            promoteLimitLogService.insertPromoteLimitLog(promoteTransBo, promoteApplyNo, bizSerial, now);
            bfFlowParams.add(param);
        }

        return bfFlowParams;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
