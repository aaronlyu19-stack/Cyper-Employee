package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by huangshimin on 2020-06-30.
 */
@Slf4j
@Service
public class CiticcfcFixUploadDataService {

    private static final String FIX_UPLOAD_DATA = "fundcore_file_collect_upload";

    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    public void uploadFile(String externalData) {
        // 入参格式为：CITICCFC,CREDIT|LEND,0,1000
        // CITICCFC_CREDIT
        // CITICCFC_LEND
        // ,0,1000
        List<String> strings = Splitter.on(",").splitToList(externalData);
        String loanOrg = strings.get(0);
        String bizEnum = loanOrg.substring(0, loanOrg.indexOf("_"));
        BizSupportEnum bizSupportEnum = BizSupportEnum.valueOf(bizEnum);
        Integer curPage = Integer.valueOf(strings.get(1));
        Integer pageSize = Integer.valueOf(strings.get(2));
        List<StageOrder> fixStageOrderList = getFixStageOrderList(loanOrg, curPage, pageSize, 0);
        List<BfFlowParam> bfFlowParams = Lists.newArrayList();
        while (CollectionUtils.isNotEmpty(fixStageOrderList)) {
            log.info("{}中信补传数量:{}", externalData, fixStageOrderList.size());
            for (StageOrder order : fixStageOrderList) {
                String bizSerial = String.join("_", bizSupportEnum.name(), order.getStageOrderNo(), String.valueOf(System.currentTimeMillis()));
                LendForm lendForm = new LendForm();
                lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
                lendForm.setUid(order.getUid());
                lendForm.setStageOrderNo(order.getStageOrderNo());
                lendForm.setBizSerial(bizSerial);
                lendForm.setDebitCardNo(order.getLendCardNo());
                LendTransBo lendTransBo = LendTransBo.builder()
                        .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                        .lendForm(lendForm)
                        .lendProcess(LendProcessParam.builder()
                                .creditApplyNo(order.getTransSerial())
                                .applyNo(order.getTransSerial())
                                .creditResult(CreditApplyResult.builder().applyNo(order.getTransSerial()).build())
                                .build())
                        .bizSupport(bizSupportEnum)
                        .build();

                BfFlowParam param = BfFlowParam.builder()
                        .bsKey(FIX_UPLOAD_DATA)
                        .bizSerial(bizSerial)
                        .bo(lendTransBo).facts(Maps.newHashMap())
                        .build();
                bfFlowParams.add(param);
            }
            Integer id = fixStageOrderList.get(fixStageOrderList.size() - 1).getId();
            fixStageOrderList = getFixStageOrderList(loanOrg, curPage, pageSize, id);
        }
        // 批量插入业务流
        bizFlowFactory.createBizFlowBatch(bfFlowParams);
    }

    private List<StageOrder> getFixStageOrderList(String externalData, Integer pageNum, Integer pageSize, Integer id) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andUserTypeEqualTo(externalData).andIdGreaterThan(id)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stageOrderExample.setOrderByClause("stage_order_no limit " + pageSize);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }
}
